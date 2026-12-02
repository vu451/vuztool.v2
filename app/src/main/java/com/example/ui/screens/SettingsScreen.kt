package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.SystemSettingsState
import com.example.data.model.AppLanguage
import com.example.data.model.AuthSessionState
import com.example.data.remote.BackendProbeResult
import com.example.data.remote.NetworkStatus
import com.example.tools.CacheCleanupInfo
import com.example.ui.components.CyberCard
import com.example.ui.components.LanguageToggleButton
import com.example.ui.components.NeonBadge
import com.example.ui.components.TerminalOutputBox
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
  session: AuthSessionState,
  language: AppLanguage,
  settings: SystemSettingsState,
  networkStatus: NetworkStatus,
  cacheInfo: CacheCleanupInfo,
  pendingSyncCount: Int,
  hasFirebaseUser: Boolean,
  hasLocalSession: Boolean,
  backendProbe: BackendProbeResult?,
  onToggleLanguage: () -> Unit,
  onSetDataSaver: (Boolean) -> Unit,
  onSetAutoSync: (Boolean) -> Unit,
  onClearCache: () -> Unit,
  onExportPersonalUri: (Uri) -> Unit,
  onDeleteAllPersonalData: () -> Unit,
  onProbeBackend: (String) -> Unit,
  onSignOutGoogle: () -> Unit,
  onLogout: () -> Unit,
) {
  var backendUrl by remember(settings.backendUrl) { mutableStateOf(settings.backendUrl) }
  var updateCheckMessage by remember { mutableStateOf<String?>(null) }
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var showFirebaseGuide by remember { mutableStateOf(false) }

  val exportLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri != null) {
      onExportPersonalUri(uri)
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianBg)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    contentPadding = PaddingValues(vertical = 12.dp),
  ) {
    // Language Toggle
    item {
      CyberCard(accentColor = NeonCyan) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(VuzStrings.t(language, "Ngôn ngữ giao diện", "Interface Language"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(VuzStrings.t(language, "Mặc định Tiếng Việt, hỗ trợ chuyển nhanh Việt/Anh", "Vietnamese default, instant VI/EN toggle"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          }
          LanguageToggleButton(language = language, onToggle = onToggleLanguage)
        }
      }
    }

    // Sync & Data Saver Controls
    item {
      CyberCard(accentColor = ElectricPurple) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.Sync, contentDescription = null, tint = ElectricPurple)
          Text(VuzStrings.t(language, "Đồng bộ & Tiết kiệm Dữ liệu", "Sync & Data Saver"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(VuzStrings.t(language, "Tự động đồng bộ Firebase", "Auto-sync to Firebase"), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(VuzStrings.t(language, "Chỉ đồng bộ khi đã đăng nhập Google", "Syncs only when signed in with Google"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          }
          Switch(checked = settings.autoSyncEnabled, onCheckedChange = onSetAutoSync)
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(VuzStrings.t(language, "Tiết kiệm dữ liệu (Data Saver)", "Data Saver Mode"), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(VuzStrings.t(language, "Tạm hoãn tự đồng bộ trên mạng di động 4G/5G", "Defer auto-sync on metered cellular networks"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          }
          Switch(checked = settings.dataSaverMode, onCheckedChange = onSetDataSaver)
        }
        Spacer(Modifier.height(6.dp))
        NeonBadge(
          text = if (networkStatus.isOnline) "${networkStatus.transportLabel} • Pending: $pendingSyncCount" else "OFFLINE • Pending: $pendingSyncCount",
          color = if (networkStatus.isOnline) EmeraldSuccess else AmberWarning,
        )
      }
    }

    // Privacy Center, Export & Delete Data
    item {
      CyberCard(accentColor = EmeraldSuccess) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = EmeraldSuccess)
          Text(VuzStrings.t(language, "Quyền riêng tư & Dữ liệu cá nhân", "Privacy & Data Ownership"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = VuzStrings.t(
            language,
            "• Dữ liệu cục bộ: Room SQLite + Ghi chú Vault AES-256-GCM (Android Keystore).\n• Đám mây Firebase (nếu đăng nhập Google): chỉ lưu hồ sơ, ghi chú, việc làm & chi tiêu thuộc UID của bạn.\n• Không quảng cáo, không dọn RAM/CPU giả, không thu thập dữ liệu trái phép.",
            "• Local-only: Room SQLite + AES-256-GCM Vault notes (Android Keystore).\n• Firebase Cloud (when signed in): strictly scoped to your UID.\n• Zero ads, zero fake RAM/CPU boosters, zero unauthorized telemetry.",
          ),
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { exportLauncher.launch("vuz_tool_export_${System.currentTimeMillis()}.json") },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_personal_json_button"),
          ) {
            Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(VuzStrings.t(language, "Xuất JSON", "Export JSON"), maxLines = 1)
          }
          OutlinedButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("delete_all_personal_data_button"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseDanger),
          ) {
            Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(VuzStrings.t(language, "Xóa dữ liệu", "Wipe Data"), maxLines = 1)
          }
        }
      }
    }

    // Storage / App Cache Cleanup (User-selected)
    item {
      CyberCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(VuzStrings.t(language, "Dọn bộ nhớ đệm ứng dụng", "App Cache Cleaner"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            val kb = (cacheInfo.cacheBytes / 1024L).coerceAtLeast(0L)
            Text(
              text = VuzStrings.t(
                language,
                "${cacheInfo.cacheFilesCount} tệp tạm ($kb KB) trong cacheDir của Vuz Tool",
                "${cacheInfo.cacheFilesCount} temporary files ($kb KB) in Vuz Tool cache",
              ),
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
          FilledTonalButton(
            onClick = onClearCache,
            modifier = Modifier.heightIn(min = 48.dp).testTag("clear_app_cache_button"),
          ) {
            Text(VuzStrings.t(language, "Dọn Cache", "Clear"))
          }
        }
      }
    }

    // App Update Checker + Firebase Setup Info
    item {
      CyberCard(accentColor = ElectricPurple) {
        Text(VuzStrings.t(language, "Kiểm tra cập nhật & Hướng dẫn Firebase", "Updates & Firebase Console Guide"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text("Current: v2.0.0 • Channel: ${settings.updateChannel} • Published: v${settings.latestPublishedVersion}", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = {
              updateCheckMessage = when {
                settings.updatePaused -> VuzStrings.t(language, "Kênh phát hành đang tạm dừng bởi Admin.", "Release channel paused by Admin.")
                settings.latestPublishedVersion != "2.0.0" -> VuzStrings.t(language, "Có bản mới ${settings.latestPublishedVersion}: ${settings.updateReleaseNotes}", "New version ${settings.latestPublishedVersion}: ${settings.updateReleaseNotes}")
                else -> VuzStrings.t(language, "Bạn đang dùng phiên bản mới nhất (2.0.0).", "You are up to date (v2.0.0).")
              }
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Text(VuzStrings.t(language, "Cập nhật", "Check Update"), maxLines = 1)
          }
          OutlinedButton(
            onClick = { showFirebaseGuide = true },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Text(VuzStrings.t(language, "Cấu hình Firebase", "Firebase Guide"), maxLines = 1)
          }
        }
        updateCheckMessage?.let {
          Spacer(Modifier.height(6.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
        }
      }
    }

    // Termux / Python Companion Server
    item {
      CyberCard {
        Text(VuzStrings.t(language, "Kết nối Vuz Hub Server (Python / Termux)", "Vuz Hub Python Server Sync"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
          value = backendUrl,
          onValueChange = { backendUrl = it },
          label = { Text("Backend URL (HTTPS or http://127.0.0.1:8787)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = { onProbeBackend(backendUrl) }) {
          Text(VuzStrings.t(language, "Kiểm tra /api/health", "Test /api/health"))
        }
        backendProbe?.let { p ->
          Spacer(Modifier.height(6.dp))
          NeonBadge(
            text = if (p.reachable) "ONLINE (${p.latencyMs}ms)" else "OFFLINE: ${p.detail}",
            color = if (p.reachable) EmeraldSuccess else AmberWarning,
          )
        }
      }
    }

    item {
      TerminalOutputBox(
        title = "Vuz Hub Companion Summary",
        lines = listOf(
          "Workspace" to "${session.username} (${session.role.dbValue})",
          "Device ID" to session.deviceId,
          "Termux CLI" to "python3 vuz.py --diag",
          "Firebase DB" to "Firestore + App Check + AI Logic",
        ),
        rawOutput = "Free, Ad-Free, Zero Unauthorized Telemetry • Android 10+ Ready",
      )
    }

    if (hasFirebaseUser) {
      item {
        OutlinedButton(
          onClick = onSignOutGoogle,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarning),
          modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
          Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(VuzStrings.t(language, "Đăng xuất tài khoản Google", "Sign Out Google Account"))
        }
      }
    }

    if (hasLocalSession) {
      item {
        Button(
          onClick = onLogout,
          colors = ButtonDefaults.buttonColors(containerColor = VuzRed),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(VuzStrings.t(language, "Đăng xuất tài khoản Vuz Local", "Sign Out Local Account"))
        }
      }
    }
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      containerColor = SurfaceDark,
      title = { Text(VuzStrings.t(language, "Xác nhận xóa toàn bộ dữ liệu?", "Confirm Full Data Wipe?"), color = RoseDanger) },
      text = {
        Text(
          VuzStrings.t(
            language,
            "Thao tác này sẽ xóa toàn bộ Ghi chú, Công việc và Chi tiêu cá nhân trên thiết bị này (và trên Firestore nếu đang đăng nhập Google).",
            "This deletes all Notes, To-dos, and Expenses stored on this device (and in Firestore if signed in with Google).",
          ),
          color = TextSecondary,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteAllPersonalData()
            showDeleteConfirm = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = RoseDanger),
        ) {
          Text(VuzStrings.t(language, "Xóa vĩnh viễn", "Delete All"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text(VuzStrings.t(language, "Hủy", "Cancel")) }
      },
    )
  }

  if (showFirebaseGuide) {
    AlertDialog(
      onDismissRequest = { showFirebaseGuide = false },
      containerColor = SurfaceDark,
      title = { Text(VuzStrings.t(language, "Hướng dẫn Firebase Backend", "Firebase Backend Setup"), color = NeonCyan) },
      text = {
        Column(modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            VuzStrings.t(
              language,
              "1. Firebase Authentication: Bật Google Sign-In trong Firebase Console và thêm SHA-1 / SHA-256 của bản build.\n" +
                "2. Cloud Firestore: Đã tích hợp database 'ai-studio-android-vuztool-...' và firestore.rules phân quyền theo UID.\n" +
                "3. Firebase AI Logic & App Check: Đã tích hợp tự động, không nhúng API Key bí mật vào APK.\n" +
                "4. Tham khảo chi tiết trong tệp FIREBASE_SETUP.md ở thư mục gốc dự án.",
              "1. Firebase Authentication: Enable Google Sign-In in Firebase Console with your app's SHA-1 / SHA-256.\n" +
                "2. Cloud Firestore: Configured with UID-scoped firestore.rules.\n" +
                "3. Firebase AI Logic & App Check: Built-in with zero secret keys embedded in the APK.\n" +
                "4. See FIREBASE_SETUP.md at the project root for full step-by-step instructions.",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
          )
        }
      },
      confirmButton = {
        Button(onClick = { showFirebaseGuide = false }) { Text(VuzStrings.t(language, "Đóng", "Close")) }
      },
    )
  }
}
