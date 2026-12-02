package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.*
import com.example.security.configureAppCheck
import com.example.tools.ReminderNotifier
import com.example.ui.PersonalSyncViewModel
import com.example.ui.VuzViewModel
import com.example.ui.components.LanguageToggleButton
import com.example.ui.components.NeonBadge
import com.example.ui.components.VuzLogoHeader
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

private enum class MainDestination(val route: String, val icon: ImageVector, val showInBar: Boolean) {
  HOME("dashboard", Icons.Filled.Dashboard, true),
  PERSONAL("personal", Icons.Filled.Widgets, true),
  TOOLS("tools", Icons.Filled.Build, true),
  AI("ai_hub", Icons.Filled.AutoAwesome, true),
  PROFILE("profile", Icons.Filled.AccountCircle, true),
  CATEGORIES("categories", Icons.Filled.Category, false),
  ONLINE("online_center", Icons.Filled.Public, false),
  SETTINGS("settings", Icons.Filled.Settings, false),
  LICENSES("licenses", Icons.Filled.VerifiedUser, false),
  ADMIN("admin", Icons.Filled.AdminPanelSettings, false),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    ReminderNotifier.ensureChannel(this)
    enableEdgeToEdge()
    setContent {
      VuzToolTheme {
        VuzToolApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VuzToolApp(
  vm: VuzViewModel = viewModel(),
  syncVm: PersonalSyncViewModel = viewModel(),
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isBooting by vm.isBooting.collectAsStateWithLifecycle()
  val session by vm.session.collectAsStateWithLifecycle()
  val firebaseUser by syncVm.firebaseUser.collectAsStateWithLifecycle()
  val settings by vm.settings.collectAsStateWithLifecycle()
  val superAdminCount by vm.superAdminCount.collectAsStateWithLifecycle()
  val license by vm.licenseSummary.collectAsStateWithLifecycle()
  val banner by vm.statusBanner.collectAsStateWithLifecycle()
  val syncBanner by syncVm.messageBanner.collectAsStateWithLifecycle()
  val recoveryCodes by vm.recoveryCodesOnce.collectAsStateWithLifecycle()

  val networkStatus by syncVm.networkStatus.collectAsStateWithLifecycle()
  val notes by syncVm.notes.collectAsStateWithLifecycle()
  val conflictNotes by syncVm.conflictNotes.collectAsStateWithLifecycle()
  val todos by syncVm.todos.collectAsStateWithLifecycle()
  val expenses by syncVm.expenses.collectAsStateWithLifecycle()
  val pendingSyncCount by syncVm.pendingSyncCount.collectAsStateWithLifecycle()
  val isSyncing by syncVm.isSyncing.collectAsStateWithLifecycle()
  val lastSyncSummary by syncVm.lastSyncSummary.collectAsStateWithLifecycle()
  val speedTestRunning by syncVm.speedTestRunning.collectAsStateWithLifecycle()
  val speedTestResult by syncVm.speedTestResult.collectAsStateWithLifecycle()
  val cacheInfo by syncVm.cacheInfo.collectAsStateWithLifecycle()

  val plans by vm.plans.collectAsStateWithLifecycle()
  val toolConfigs by vm.toolConfigs.collectAsStateWithLifecycle()
  val aiConfigs by vm.aiConfigs.collectAsStateWithLifecycle()
  val plugins by vm.plugins.collectAsStateWithLifecycle()
  val notifications by vm.notifications.collectAsStateWithLifecycle()
  val campaigns by vm.campaigns.collectAsStateWithLifecycle()
  val userHistory by vm.userToolHistory.collectAsStateWithLifecycle()
  val userPayments by vm.userPayments.collectAsStateWithLifecycle()
  val userLicenseHistory by vm.userLicenseHistory.collectAsStateWithLifecycle()
  val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
  val aiSending by vm.aiSending.collectAsStateWithLifecycle()
  val streamingAiText by vm.streamingAiText.collectAsStateWithLifecycle()
  val toolRunState by vm.toolRunState.collectAsStateWithLifecycle()
  val backendProbe by vm.backendProbe.collectAsStateWithLifecycle()

  val allUsers by vm.allUsers.collectAsStateWithLifecycle()
  val activeSessions by vm.activeSessions.collectAsStateWithLifecycle()
  val allPayments by vm.allPayments.collectAsStateWithLifecycle()
  val allCodes by vm.allCodes.collectAsStateWithLifecycle()
  val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()
  val allToolHistory by vm.allToolHistory.collectAsStateWithLifecycle()

  LaunchedEffect(session?.username) {
    syncVm.bindLocalUsername(session?.username)
  }

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(banner) {
    val msg = banner
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      vm.clearBanner()
    }
  }
  LaunchedEffect(syncBanner) {
    val msg = syncBanner
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      syncVm.clearMessage()
    }
  }

  val language = settings.language
  var currentDest by remember { mutableStateOf(MainDestination.HOME) }
  var pendingToolOpen by remember { mutableStateOf<ToolDefinition?>(null) }
  var pendingToolCategory by remember { mutableStateOf<ToolCategory?>(null) }
  var pendingAiPrompt by remember { mutableStateOf<String?>(null) }
  var personalTab by remember { mutableStateOf(PersonalTab.NOTES) }
  var personalUtility by remember { mutableStateOf(DailyUtilityTool.CALCULATOR) }
  var showGuideDialog by remember { mutableStateOf(false) }

  val isWorkspaceEntered = !isBooting && settings.onboardingCompleted &&
    (session != null || firebaseUser != null || settings.guestOfflineActive)

  if (isWorkspaceEntered && currentDest != MainDestination.HOME) {
    BackHandler { currentDest = MainDestination.HOME }
  }

  Scaffold(
    containerColor = ObsidianBg,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    if (isBooting) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding).background(ObsidianBg),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
          VuzLogoHeader()
          CircularProgressIndicator(color = NeonCyan)
        }
      }
      return@Scaffold
    }

    if (!settings.onboardingCompleted) {
      OnboardingScreen(
        language = language,
        onToggleLanguage = vm::toggleLanguage,
        onFinish = vm::completeOnboarding,
        modifier = Modifier.padding(innerPadding),
      )
      return@Scaffold
    }

    if (!isWorkspaceEntered) {
      AuthScreen(
        language = language,
        superAdminExists = superAdminCount > 0,
        onToggleLanguage = vm::toggleLanguage,
        onGoogleSignIn = { syncVm.signInWithGoogle(context) },
        onContinueOffline = vm::enterGuestOfflineMode,
        onCreateSuperAdmin = vm::createSuperAdmin,
        onLogin = vm::login,
        onRegisterFree = vm::registerFreeUser,
        onRecover = vm::recoverPassword,
        modifier = Modifier.padding(innerPadding),
      )
      return@Scaffold
    }

    val activeSession = session ?: AuthSessionState(
      userId = 0L,
      username = firebaseUser?.displayName?.takeIf { it.isNotBlank() }
        ?: firebaseUser?.email?.substringBefore("@")
        ?: VuzStrings.t(language, "Khách", "Guest"),
      role = UserRole.USER,
      permissions = emptySet(),
      sessionToken = "workspace",
      deviceId = vm.repo.deviceId,
    )

    val barDestinations = remember { MainDestination.entries.filter { it.showInBar } }
    val drawerDestinations = remember(session?.role) {
      buildList {
        add(MainDestination.HOME)
        add(MainDestination.PERSONAL)
        add(MainDestination.ONLINE)
        add(MainDestination.CATEGORIES)
        add(MainDestination.TOOLS)
        add(MainDestination.AI)
        add(MainDestination.PROFILE)
        if (session != null) {
          add(MainDestination.LICENSES)
          if (session!!.role != UserRole.USER) {
            add(MainDestination.ADMIN)
          }
        }
        add(MainDestination.SETTINGS)
      }
    }

    fun destLabel(d: MainDestination): String = when (d) {
      MainDestination.HOME -> VuzStrings.navHome(language)
      MainDestination.PERSONAL -> VuzStrings.t(language, "Hằng ngày", "Daily")
      MainDestination.TOOLS -> VuzStrings.navTools(language)
      MainDestination.AI -> VuzStrings.navAi(language)
      MainDestination.PROFILE -> VuzStrings.t(language, "Tài khoản", "Profile")
      MainDestination.CATEGORIES -> VuzStrings.t(language, "Danh mục", "Categories")
      MainDestination.ONLINE -> VuzStrings.t(language, "Trực tuyến", "Online")
      MainDestination.LICENSES -> VuzStrings.navLicenses(language)
      MainDestination.ADMIN -> VuzStrings.navAdmin(language)
      MainDestination.SETTINGS -> VuzStrings.navSettings(language)
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)

    ModalNavigationDrawer(
      drawerState = drawerState,
      drawerContent = {
        ModalDrawerSheet(drawerContainerColor = SurfaceDark) {
          Spacer(Modifier.height(16.dp))
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            VuzLogoHeader(subtitle = "${activeSession.username} • ${if (networkStatus.isOnline) "ONLINE" else "OFFLINE"}")
          }
          Spacer(Modifier.height(14.dp))
          HorizontalDivider(color = SurfaceBorder)
          Spacer(Modifier.height(8.dp))
          drawerDestinations.forEach { d ->
            NavigationDrawerItem(
              selected = currentDest == d,
              onClick = {
                currentDest = d
                scope.launch { drawerState.close() }
              },
              icon = { Icon(d.icon, contentDescription = null) },
              label = { Text(destLabel(d)) },
              modifier = Modifier.padding(horizontal = 12.dp),
            )
          }
        }
      },
    ) {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .background(ObsidianBg),
      ) {
        val useRail = maxWidth >= 600.dp
        Row(modifier = Modifier.fillMaxSize()) {
          if (useRail) {
            NavigationRail(containerColor = SurfaceDark) {
              Spacer(Modifier.height(12.dp))
              barDestinations.forEach { d ->
                NavigationRailItem(
                  selected = currentDest == d,
                  onClick = { currentDest = d },
                  icon = { Icon(d.icon, contentDescription = destLabel(d)) },
                  label = { Text(destLabel(d), maxLines = 1) },
                  modifier = Modifier.testTag("nav_${d.route}"),
                )
              }
            }
          }

          Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            // Top Header Bar
            Surface(color = SurfaceDark, tonalElevation = 2.dp) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  IconButton(
                    onClick = { scope.launch { drawerState.open() } },
                    modifier = Modifier.size(48.dp).testTag("open_drawer_button"),
                  ) {
                    Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = NeonCyan)
                  }
                  VuzLogoHeader(
                    subtitle = "${activeSession.username} • ${if (firebaseUser != null) "Cloud Sync" else "Local"}",
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  NeonBadge(
                    text = if (networkStatus.isOnline) "ON" else "OFF",
                    color = if (networkStatus.isOnline) EmeraldSuccess else AmberWarning,
                  )
                  IconButton(
                    onClick = { showGuideDialog = true },
                    modifier = Modifier.size(48.dp).testTag("hdsd_guide_button"),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                      contentDescription = VuzStrings.t(language, "Hướng dẫn sử dụng", "User Guide"),
                      tint = NeonCyan,
                    )
                  }
                  LanguageToggleButton(language = language, onToggle = vm::toggleLanguage)
                }
              }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
              when (currentDest) {
                MainDestination.HOME -> DashboardScreen(
                  session = activeSession,
                  language = language,
                  settings = settings,
                  license = license,
                  networkStatus = networkStatus,
                  pendingSyncCount = pendingSyncCount,
                  isSyncing = isSyncing,
                  notesCount = notes.size,
                  pendingTodosCount = todos.count { !it.completed },
                  monthExpenseVnd = expenses.filter { it.entryType == ExpenseEntryType.EXPENSE.code }.sumOf { it.amountVnd },
                  toolConfigs = toolConfigs,
                  recentHistory = userHistory,
                  notifications = notifications,
                  onOpenPersonalTab = { tab, util ->
                    personalTab = tab
                    personalUtility = util
                    currentDest = MainDestination.PERSONAL
                  },
                  onOpenOnlineCenter = { currentDest = MainDestination.ONLINE },
                  onSyncNow = { syncVm.triggerSync(silent = false) },
                  onNavigateTools = { currentDest = MainDestination.TOOLS },
                  onNavigateAi = { prompt ->
                    pendingAiPrompt = prompt
                    currentDest = MainDestination.AI
                  },
                  onNavigateLicenses = { currentDest = MainDestination.LICENSES },
                  onOpenTool = { tool ->
                    pendingToolOpen = tool
                    currentDest = MainDestination.TOOLS
                  },
                  onRefreshLicense = vm::refreshLicense,
                  onTransferDevice = vm::transferDevice,
                  onMarkNotifsRead = vm::markNotificationsRead,
                )

                MainDestination.PERSONAL -> PersonalScreen(
                  language = language,
                  settings = settings,
                  notes = notes,
                  conflictNotes = conflictNotes,
                  todos = todos,
                  expenses = expenses,
                  initialTab = personalTab,
                  initialUtility = personalUtility,
                  onSaveNote = syncVm::saveNote,
                  decodeNote = syncVm::decodeNote,
                  onToggleNotePin = syncVm::toggleNotePin,
                  onDeleteNote = syncVm::deleteNote,
                  onResolveConflict = syncVm::resolveNoteConflict,
                  onSaveTodo = syncVm::saveTodo,
                  onToggleTodoDone = syncVm::toggleTodoDone,
                  onDeleteTodo = syncVm::deleteTodo,
                  onSaveExpense = syncVm::saveExpense,
                  onDeleteExpense = syncVm::deleteExpense,
                  onSetMonthlyBudget = syncVm::setMonthlyBudget,
                  onSaveClipboardSnippet = syncVm::saveClipboardSnippet,
                  onClearClipboardHistory = syncVm::clearClipboardHistory,
                )

                MainDestination.TOOLS -> ToolCenterScreen(
                  language = language,
                  toolConfigs = toolConfigs,
                  history = userHistory,
                  plugins = plugins,
                  runState = toolRunState,
                  selectedToolToOpen = pendingToolOpen,
                  initialCategory = pendingToolCategory,
                  onConsumeInitialCategory = { pendingToolCategory = null },
                  onClearSelectedTool = { pendingToolOpen = null },
                  onRunTool = vm::runTool,
                  onClearResult = vm::clearToolResult,
                  onToggleFavorite = vm::toggleFavorite,
                  onInstallPlugin = vm::installPlugin,
                  onTogglePluginTrust = vm::togglePluginTrust,
                  onRunPlugin = vm::runPlugin,
                )

                MainDestination.AI -> AiAssistantScreen(
                  language = language,
                  aiConfigs = aiConfigs,
                  messages = aiMessages,
                  isSending = aiSending,
                  streamingText = streamingAiText,
                  isOnline = networkStatus.isOnline,
                  prefillPrompt = pendingAiPrompt,
                  onConsumePrefill = { pendingAiPrompt = null },
                  onSendMessage = vm::sendAiMessage,
                  onApproveAgentTool = vm::approveAgentTool,
                  onClearChat = vm::clearAiChat,
                  onSaveProvider = vm::saveAiProvider,
                  onTestProvider = vm::testAiProvider,
                )

                MainDestination.PROFILE -> key(firebaseUser?.uid) {
                  ProfileScreen(
                    language = language,
                    firebaseUser = firebaseUser,
                    localSession = session,
                    license = license,
                    networkStatus = networkStatus,
                    settings = settings,
                    pendingSyncCount = pendingSyncCount,
                    isSyncing = isSyncing,
                    lastSyncSummary = lastSyncSummary,
                    onSignInGoogle = { syncVm.signInWithGoogle(context) },
                    onSignOutGoogle = { syncVm.signOutGoogle(context) },
                    onSyncNow = { syncVm.triggerSync(silent = false) },
                    onSwitchToLocalAuth = { vm.leaveGuestToAuth() },
                    onNavigateSettings = { currentDest = MainDestination.SETTINGS },
                    onNavigateLicenses = { currentDest = MainDestination.LICENSES },
                  )
                }

                MainDestination.CATEGORIES -> CategoriesScreen(
                  language = language,
                  onOpenPersonalTab = { tab, util ->
                    personalTab = tab
                    personalUtility = util
                    currentDest = MainDestination.PERSONAL
                  },
                  onOpenOnlineCenter = { currentDest = MainDestination.ONLINE },
                  onOpenToolCategory = { cat ->
                    pendingToolCategory = cat
                    currentDest = MainDestination.TOOLS
                  },
                )

                MainDestination.ONLINE -> OnlineCenterScreen(
                  language = language,
                  networkStatus = networkStatus,
                  settings = settings,
                  speedTestRunning = speedTestRunning,
                  speedTestResult = speedTestResult,
                  toolRunState = toolRunState,
                  onRunSpeedTest = syncVm::runSpeedTest,
                  onRunNetworkTool = vm::runTool,
                )

                MainDestination.LICENSES -> LicensePaymentScreen(
                  session = activeSession,
                  language = language,
                  settings = settings,
                  license = license,
                  plans = plans,
                  campaigns = campaigns,
                  payments = userPayments,
                  licenseHistory = userLicenseHistory,
                  onRedeemCode = vm::redeemCode,
                  onRequestBankTransfer = vm::requestBankTransfer,
                  onClaimCampaign = vm::claimCampaign,
                  onRefreshLicense = vm::refreshLicense,
                  onTransferDevice = vm::transferDevice,
                )

                MainDestination.ADMIN -> AdminCenterScreen(
                  session = activeSession,
                  language = language,
                  settings = settings,
                  users = allUsers,
                  sessions = activeSessions,
                  payments = allPayments,
                  codes = allCodes,
                  plans = plans,
                  toolConfigs = toolConfigs,
                  auditLogs = auditLogs,
                  allHistory = allToolHistory,
                  backendProbe = backendProbe,
                  onCreateAdmin = vm::createAdmin,
                  onToggleUserLock = vm::toggleUserLock,
                  onResetDevice = vm::resetDeviceBinding,
                  onGrantPlan = vm::grantUserPlan,
                  onResolvePayment = vm::resolvePayment,
                  onGenerateCode = vm::generateCode,
                  onUpdatePlan = vm::updatePlan,
                  onToggleToolEnabled = vm::toggleToolEnabled,
                  onPublishUpdate = vm::publishUpdate,
                  onBroadcastNotif = vm::broadcastNotification,
                  onRevokeSession = vm::revokeSession,
                  onProbeBackend = vm::probeBackend,
                  onExportBackup = vm::exportBackup,
                  onRestoreBackup = vm::restoreBackup,
                )

                MainDestination.SETTINGS -> SettingsScreen(
                  session = activeSession,
                  language = language,
                  settings = settings,
                  networkStatus = networkStatus,
                  cacheInfo = cacheInfo,
                  pendingSyncCount = pendingSyncCount,
                  hasFirebaseUser = firebaseUser != null,
                  hasLocalSession = session != null,
                  backendProbe = backendProbe,
                  onToggleLanguage = vm::toggleLanguage,
                  onSetDataSaver = syncVm::setDataSaverMode,
                  onSetAutoSync = syncVm::setAutoSyncEnabled,
                  onClearCache = syncVm::clearAppCache,
                  onExportPersonalUri = syncVm::exportPersonalDataToUri,
                  onDeleteAllPersonalData = syncVm::deleteAllPersonalData,
                  onProbeBackend = vm::probeBackend,
                  onSignOutGoogle = { syncVm.signOutGoogle(context) },
                  onLogout = vm::logout,
                )
              }
            }

            if (!useRail) {
              NavigationBar(
                containerColor = SurfaceDark,
                windowInsets = WindowInsets(0, 0, 0, 0),
              ) {
                barDestinations.forEach { d ->
                  NavigationBarItem(
                    selected = currentDest == d,
                    onClick = { currentDest = d },
                    icon = { Icon(d.icon, contentDescription = destLabel(d)) },
                    label = { Text(destLabel(d), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_${d.route}"),
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  recoveryCodes?.let { codes ->
    AlertDialog(
      onDismissRequest = vm::dismissRecoveryCodes,
      containerColor = SurfaceDark,
      title = {
        Text(
          VuzStrings.t(language, "Lưu Mã Khôi Phục Một Lần", "Save One-Time Recovery Codes"),
          color = AmberWarning,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            VuzStrings.t(
              language,
              "Hãy lưu các mã này ở nơi an toàn. Chỉ hiển thị một lần duy nhất (chỉ bản băm SHA-256 được lưu trong hệ thống):",
              "Store these codes safely. Shown once only (only SHA-256 hashes are stored):",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          codes.forEach { c ->
            Text(text = c, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          cm.setPrimaryClip(ClipData.newPlainText("vuz_recovery_codes", codes.joinToString("\n")))
          vm.dismissRecoveryCodes()
        }) {
          Text(VuzStrings.t(language, "Sao chép & Đóng", "Copy & Close"))
        }
      },
    )
  }

  if (showGuideDialog) {
    AlertDialog(
      onDismissRequest = { showGuideDialog = false },
      containerColor = SurfaceDark,
      title = {
        Text(
          VuzStrings.t(language, "Hướng Dẫn Sử Dụng Vuz Tool", "Vuz Tool User Guide"),
          color = NeonCyan,
        )
      },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 460.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            VuzStrings.t(
              language,
              "1. Hằng ngày & Kho bảo mật:\n• Tạo ghi chú thường hoặc bật 'AES-GCM Encrypt' để bảo vệ mật khẩu/bí mật bằng Android Keystore.\n• Theo dõi Việc làm, Hạn hoàn thành, Chi tiêu hằng tháng và sử dụng Máy tính khoa học, Đổi đơn vị, Bấm giờ, Quét/Tạo QR.\n\n2. Đồng bộ Firebase & Ngoại tuyến:\n• Mọi dữ liệu luôn lưu cục bộ trên máy trước. Đăng nhập Google ở tab Tài khoản để đồng bộ hai chiều lên Cloud Firestore.\n\n3. Trợ lý AI (Firebase AI + BYOK):\n• Dùng ngay Firebase AI (Gemini) không cần khóa API khi có mạng, hoặc chọn Local Engine ngoại tuyến, hoặc nhập khóa BYOK trong mục 'AI / BYOK'.\n\n4. Trung tâm Online & 67 Công cụ:\n• Mở Menu (góc trên trái) để vào Trung tâm Trực tuyến (Speed Test, làm sạch URL, IP/DNS/SSL) hoặc Cài đặt (Xuất JSON, Dọn Cache, Xóa dữ liệu).",
              "1. Daily Organizer & Encrypted Vault:\n• Store quick notes or enable AES-GCM encryption via Android Keystore.\n• Manage To-dos, Budgets, Scientific Calculator, Unit Converter, Timer, and QR Scanner/Generator.\n\n2. Firebase Sync & Offline-First:\n• Everything works offline in Room first. Sign in with Google in Profile for two-way Cloud Firestore sync.\n\n3. AI Hub (Firebase AI + BYOK):\n• Use Firebase AI (Gemini) zero-key online, Local Engine offline, or personal BYOK keys.\n\n4. Online Center & 67 Tools:\n• Open the top-left Menu drawer for Online Center (Speed Test, URL Cleaner, IP/DNS/SSL) and Settings (JSON export, Cache cleaner, Wipe data).",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
          )
        }
      },
      confirmButton = {
        Button(onClick = { showGuideDialog = false }) {
          Text(VuzStrings.t(language, "Đã hiểu", "Got it"))
        }
      },
    )
  }
}
