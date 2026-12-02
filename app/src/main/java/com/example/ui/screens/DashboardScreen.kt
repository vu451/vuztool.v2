package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.NotificationEntity
import com.example.data.local.SystemSettingsState
import com.example.data.local.ToolConfigEntity
import com.example.data.local.ToolHistoryEntity
import com.example.data.model.*
import com.example.data.remote.NetworkStatus
import com.example.tools.ToolDefinitions
import com.example.ui.components.*
import com.example.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class QuickShortcut(
  val titleVi: String,
  val titleEn: String,
  val icon: ImageVector,
  val onClick: () -> Unit,
)

@Composable
fun DashboardScreen(
  session: AuthSessionState,
  language: AppLanguage,
  settings: SystemSettingsState,
  license: LicenseStatusSummary?,
  networkStatus: NetworkStatus,
  pendingSyncCount: Int,
  isSyncing: Boolean,
  notesCount: Int,
  pendingTodosCount: Int,
  monthExpenseVnd: Long,
  toolConfigs: List<ToolConfigEntity>,
  recentHistory: List<ToolHistoryEntity>,
  notifications: List<NotificationEntity>,
  onOpenPersonalTab: (PersonalTab, DailyUtilityTool) -> Unit,
  onOpenOnlineCenter: () -> Unit,
  onSyncNow: () -> Unit,
  onNavigateTools: () -> Unit,
  onNavigateAi: (String?) -> Unit,
  onNavigateLicenses: () -> Unit,
  onOpenTool: (ToolDefinition) -> Unit,
  onRefreshLicense: () -> Unit,
  onTransferDevice: () -> Unit,
  onMarkNotifsRead: () -> Unit,
) {
  var quickPrompt by remember { mutableStateOf("") }
  val favIds = remember(toolConfigs, settings.pinnedToolIdsCsv) {
    val pinned = settings.pinnedToolIdsCsv.split(",").filter { it.isNotBlank() }
    val dbFavs = toolConfigs.filter { it.isFavorite }.map { it.toolId }
    (dbFavs + pinned).toSet()
  }
  val favoriteTools = remember(favIds) {
    val list = ToolDefinitions.allTools.filter { it.id in favIds }
    if (list.isNotEmpty()) list else ToolDefinitions.allTools.take(6)
  }
  val unreadCount = notifications.count { !it.isRead }
  val dateFmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
  val vndFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

  val categoryUsage = remember(recentHistory, language) {
    ToolCategory.entries.take(5).map { cat ->
      val label = if (language == AppLanguage.VI) cat.labelVi else cat.labelEn
      label to recentHistory.count { it.category == cat.id }
    }
  }

  val shortcuts = remember(onOpenPersonalTab, onOpenOnlineCenter) {
    listOf(
      QuickShortcut("Ghi chú", "Notes", Icons.Filled.EditNote) {
        onOpenPersonalTab(PersonalTab.NOTES, DailyUtilityTool.CALCULATOR)
      },
      QuickShortcut("Việc làm", "To-dos", Icons.Filled.Checklist) {
        onOpenPersonalTab(PersonalTab.TODOS, DailyUtilityTool.CALCULATOR)
      },
      QuickShortcut("Chi tiêu", "Budget", Icons.Filled.AccountBalanceWallet) {
        onOpenPersonalTab(PersonalTab.EXPENSES, DailyUtilityTool.CALCULATOR)
      },
      QuickShortcut("Máy tính", "Calc", Icons.Filled.Calculate) {
        onOpenPersonalTab(PersonalTab.UTILITIES, DailyUtilityTool.CALCULATOR)
      },
      QuickShortcut("Quét QR", "QR", Icons.Filled.QrCode2) {
        onOpenPersonalTab(PersonalTab.UTILITIES, DailyUtilityTool.QR)
      },
      QuickShortcut("Online", "Online", Icons.Filled.Public) {
        onOpenOnlineCenter()
      },
    )
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianBg)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    contentPadding = PaddingValues(vertical = 12.dp),
  ) {
    // Hero Banner with Online / Sync Telemetry
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(152.dp)
          .clip(RoundedCornerShape(18.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_vuz_hero),
          contentDescription = "Vuz Tool Hero",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.48f))
            .padding(16.dp),
        ) {
          Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            NeonBadge(
              text = if (networkStatus.isOnline) networkStatus.transportLabel else "OFFLINE",
              color = if (networkStatus.isOnline) EmeraldSuccess else AmberWarning,
            )
            if (pendingSyncCount > 0) {
              NeonBadge(text = "$pendingSyncCount pending", color = NeonCyan)
            }
          }
          Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              NeonBadge(text = session.role.dbValue.uppercase(), color = if (session.role == UserRole.USER) NeonCyan else ElectricPurple)
              NeonBadge(text = "67 TOOLS", color = VuzRed)
            }
            Spacer(Modifier.height(6.dp))
            Text(
              text = VuzStrings.t(language, "Xin chào, ${session.username}", "Welcome, ${session.username}"),
              style = MaterialTheme.typography.headlineSmall,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = VuzStrings.t(language, "Tiện ích hằng ngày • Đồng bộ Firebase • AI", "Daily Organizer • Firebase Sync • AI"),
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }
      }
    }

    // Today Personal Summary Row
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CyberCard(
          modifier = Modifier.weight(1f).clickable { onOpenPersonalTab(PersonalTab.TODOS, DailyUtilityTool.CALCULATOR) },
          accentColor = NeonCyan,
        ) {
          Text(VuzStrings.t(language, "Việc cần làm", "Pending Tasks"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          Text("$pendingTodosCount", style = MaterialTheme.typography.headlineMedium, color = NeonCyan, fontWeight = FontWeight.Bold)
          Text(VuzStrings.t(language, "$notesCount ghi chú", "$notesCount notes"), style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        CyberCard(
          modifier = Modifier.weight(1f).clickable { onOpenPersonalTab(PersonalTab.EXPENSES, DailyUtilityTool.CALCULATOR) },
          accentColor = ElectricPurple,
        ) {
          Text(VuzStrings.t(language, "Chi tiêu", "Expenses"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          Text(
            text = "${vndFmt.format(monthExpenseVnd / 1000)}K",
            style = MaterialTheme.typography.headlineMedium,
            color = ElectricPurple,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "/ ${vndFmt.format(settings.monthlyBudgetVnd / 1000)}K đ",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
          )
        }
        CyberCard(
          modifier = Modifier.weight(1f).clickable { onSyncNow() },
          accentColor = if (pendingSyncCount > 0) AmberWarning else EmeraldSuccess,
        ) {
          Text(VuzStrings.t(language, "Đồng bộ", "Sync"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          Text(
            text = if (isSyncing) "..." else if (pendingSyncCount == 0) "OK" else "$pendingSyncCount",
            style = MaterialTheme.typography.headlineMedium,
            color = if (pendingSyncCount == 0) EmeraldSuccess else AmberWarning,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = if (networkStatus.isOnline) VuzStrings.t(language, "Chạm để Sync", "Tap to sync") else "Offline",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
          )
        }
      }
    }

    // Daily & Online Quick Shortcuts Strip
    item {
      Text(
        text = VuzStrings.t(language, "Lối tắt Hằng ngày & Trực tuyến", "Daily & Online Shortcuts"),
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
      Spacer(Modifier.height(8.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(shortcuts) { sc ->
          Surface(
            modifier = Modifier
              .width(104.dp)
              .clickable(onClick = sc.onClick),
            color = SurfaceDark,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(sc.icon, contentDescription = null, tint = NeonCyan)
              Text(
                text = VuzStrings.t(language, sc.titleVi, sc.titleEn),
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    // Update / Unread Notification Banner
    if (unreadCount > 0 || (settings.latestPublishedVersion != "2.0.0" && !settings.updatePaused)) {
      item {
        val latest = notifications.firstOrNull()
        CyberCard(accentColor = ElectricPurple) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = ElectricPurple)
              Text(
                text = if (language == AppLanguage.VI) (latest?.titleVi ?: "Thông báo mới ($unreadCount)") else (latest?.titleEn ?: "New notifications ($unreadCount)"),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
            }
            TextButton(onClick = onMarkNotifsRead) {
              Text(VuzStrings.t(language, "Đã đọc", "Mark read"), color = NeonCyan)
            }
          }
          if (latest != null) {
            Text(
              text = if (language == AppLanguage.VI) latest.bodyVi else latest.bodyEn,
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }
      }
    }

    // Quick AI Access Bar
    item {
      CyberCard(accentColor = NeonCyan) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NeonCyan)
          Text(
            text = VuzStrings.t(language, "Truy cập nhanh Trợ lý AI", "Quick AI Assistant"),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
        }
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = quickPrompt,
            onValueChange = { quickPrompt = it },
            placeholder = { Text(VuzStrings.t(language, "Hỏi AI tóm tắt, học tập, hoặc lệnh Termux...", "Ask AI anything or summarize notes...")) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("dashboard_quick_ai_input"),
          )
          FilledIconButton(
            onClick = {
              val q = quickPrompt.trim()
              quickPrompt = ""
              onNavigateAi(q.ifBlank { null })
            },
            modifier = Modifier.size(52.dp).testTag("dashboard_quick_ai_send"),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = NeonCyan, contentColor = ObsidianBg),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open AI")
          }
        }
      }
    }

    // Local License & Device Binding Card (when using local RBAC account)
    if (session.sessionToken != "workspace") {
      item {
        CyberCard(
          accentColor = if (license?.isActive == true && !license.anomalyDetected) EmeraldSuccess else AmberWarning,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = VuzStrings.t(language, "Giấy phép & Thời hạn", "License & Validity"),
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = if (language == AppLanguage.VI) (license?.planNameVi ?: "Miễn phí") else (license?.planNameEn ?: "Free"),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
              )
              val expText = license?.expiresAt?.let {
                VuzStrings.t(language, "Hết hạn: ${dateFmt.format(Date(it))}", "Expires: ${dateFmt.format(Date(it))}")
              } ?: VuzStrings.t(language, "Không giới hạn thời gian", "No expiration")
              Text(text = expText, style = MaterialTheme.typography.bodySmall, color = NeonCyan)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
              NeonBadge(
                text = if (license?.isActive == true) "ACTIVE" else "EXPIRED",
                color = if (license?.isActive == true) EmeraldSuccess else RoseDanger,
              )
              OutlinedButton(
                onClick = onNavigateLicenses,
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
              ) {
                Text(VuzStrings.t(language, "Nâng cấp", "Manage"))
              }
            }
          }
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
              onClick = onRefreshLicense,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
              Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(VuzStrings.t(language, "Làm mới Offline", "Refresh Grace"), maxLines = 1)
            }
            if (license != null && license.deviceId != session.deviceId) {
              FilledTonalButton(
                onClick = onTransferDevice,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              ) {
                Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(VuzStrings.t(language, "Chuyển máy", "Bind Device"), maxLines = 1)
              }
            }
          }
        }
      }
    }

    // Favorite Tools Strip
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = VuzStrings.t(language, "Công cụ đã ghim / phổ biến", "Pinned & Popular Tools"),
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        TextButton(onClick = onNavigateTools) {
          Text(VuzStrings.t(language, "Xem tất cả (67)", "View all (67)"), color = NeonCyan)
        }
      }
      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(favoriteTools, key = { it.id }) { tool ->
          Surface(
            modifier = Modifier
              .width(196.dp)
              .clickable { onOpenTool(tool) },
            color = SurfaceElevated,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SurfaceBorder),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                NeonBadge(
                  text = if (language == AppLanguage.VI) tool.category.labelVi else tool.category.labelEn,
                  color = NeonCyan,
                )
                RiskBadge(risk = tool.risk, lang = language)
              }
              Spacer(Modifier.height(8.dp))
              Text(
                text = if (language == AppLanguage.VI) tool.nameVi else tool.nameEn,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = tool.id,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    // Usage Chart
    item {
      CyberBarChart(
        title = VuzStrings.t(language, "Thống kê sử dụng theo nhóm", "Usage by Category"),
        entries = categoryUsage,
      )
    }

    // Recent Activity
    item {
      Text(
        text = VuzStrings.t(language, "Hoạt động gần đây", "Recent Activity"),
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
    }
    if (recentHistory.isEmpty()) {
      item {
        CyberCard {
          Text(
            text = VuzStrings.t(language, "Chưa có lượt chạy công cụ nào. Hãy mở tab Công cụ hoặc Tiện ích hằng ngày để trải nghiệm!", "No tool runs yet. Open Tools or Daily Hub to get started!"),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    } else {
      items(recentHistory.take(6), key = { it.id }) { h ->
        CyberCard(accentColor = if (h.success) EmeraldSuccess.copy(alpha = 0.5f) else RoseDanger.copy(alpha = 0.5f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = h.toolName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
              Text(text = h.outputSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
              NeonBadge(text = "${h.durationMs}ms", color = if (h.success) EmeraldSuccess else RoseDanger)
              Spacer(Modifier.height(4.dp))
              Text(text = dateFmt.format(Date(h.timestamp)), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
          }
        }
      }
    }
  }
}
