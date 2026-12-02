package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.components.CyberCard
import com.example.ui.components.LanguageToggleButton
import com.example.ui.components.NeonBadge
import com.example.ui.components.VuzLogoHeader
import com.example.ui.theme.*
import kotlinx.coroutines.launch

private data class OnboardingPage(
  val badge: String,
  val titleVi: String,
  val titleEn: String,
  val descVi: String,
  val descEn: String,
  val highlightsVi: List<String>,
  val highlightsEn: List<String>,
  val icon: ImageVector,
  val accent: Color,
)

@Composable
fun OnboardingScreen(
  language: AppLanguage,
  onToggleLanguage: () -> Unit,
  onFinish: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pages = listOf(
    OnboardingPage(
      badge = "DAILY + PRO SUITE",
      titleVi = "Tiện ích hằng ngày & 67 công cụ",
      titleEn = "Everyday Utilities & 67 Pro Tools",
      descVi = "Quản lý ghi chú mã hóa, việc cần làm, chi tiêu cá nhân, máy tính khoa học, chuyển đổi đơn vị và QR trong một không gian gọn gàng.",
      descEn = "Encrypted notes, to-dos, personal finance, scientific calculator, unit converter, and QR utilities in one streamlined deck.",
      highlightsVi = listOf("Kho ghi chú AES-256-GCM an toàn", "Chi tiêu & ngân sách trực quan", "Quét/Tạo QR, Bấm giờ & Clipboard"),
      highlightsEn = listOf("AES-256-GCM Encrypted Vault Notes", "Visual expenses & monthly budget", "QR Scanner/Generator, Timer & Clipboard"),
      icon = Icons.Filled.Widgets,
      accent = NeonCyan,
    ),
    OnboardingPage(
      badge = "OFFLINE + ONLINE",
      titleVi = "Hoạt động Offline & Online minh bạch",
      titleEn = "Seamless Offline & Online Architecture",
      descVi = "Dữ liệu cá nhân luôn lưu cục bộ trên máy bằng Room. Khi có mạng, bạn có thể đo tốc độ Internet, kiểm tra DNS/SSL, IP công khai và đồng bộ tự động.",
      descEn = "Your personal workspace is stored offline-first in Room. When online, inspect DNS/TLS, test speed, clean tracking URLs, and auto-sync.",
      highlightsVi = listOf("Hiển thị trạng thái Wi-Fi / 4G / Ngoại tuyến", "Chế độ tiết kiệm dữ liệu (Data Saver)", "Không quảng cáo, không dọn RAM/CPU giả"),
      highlightsEn = listOf("Clear Wi-Fi / Cellular / Offline indicators", "Data Saver awareness for metered networks", "Zero ads, zero fake RAM/CPU boosters"),
      icon = Icons.Filled.CloudSync,
      accent = ElectricPurple,
    ),
    OnboardingPage(
      badge = "FIREBASE + ZERO-KEY AI",
      titleVi = "Đồng bộ Firebase & Trợ lý AI",
      titleEn = "Firebase Cloud Sync & Built-in AI",
      descVi = "Đăng nhập Google để đồng bộ ghi chú, công việc và chi tiêu đa thiết bị. Hỏi đáp, tóm tắt, học tập với Firebase AI (Gemini) không cần khóa API thủ công.",
      descEn = "Sign in with Google for multi-device Firestore sync. Summarize, learn, and generate content with Firebase AI (Gemini) or your own BYOK keys.",
      highlightsVi = listOf("Chạy ngay với Tài khoản Google hoặc Ngoại tuyến", "Trợ lý AI hỗ trợ Chat, Terminal & Agent", "Xuất JSON & Xóa dữ liệu bất kỳ lúc nào"),
      highlightsEn = listOf("Use with Google Sign-In or Guest Offline mode", "Chat, Terminal & risk-gated Agent modes", "Full JSON export & instant wipe controls"),
      icon = Icons.Filled.AutoAwesome,
      accent = EmeraldSuccess,
    ),
  )

  val pagerState = rememberPagerState(pageCount = { pages.size })
  val scope = rememberCoroutineScope()

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBg)
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      VuzLogoHeader(subtitle = "ALL-IN-ONE COMPANION")
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LanguageToggleButton(language = language, onToggle = onToggleLanguage)
        TextButton(
          onClick = onFinish,
          modifier = Modifier.heightIn(min = 48.dp).testTag("onboarding_skip_button"),
        ) {
          Text(VuzStrings.t(language, "Bỏ qua", "Skip"), color = TextSecondary)
        }
      }
    }

    Spacer(Modifier.height(16.dp))

    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .widthIn(max = 560.dp),
    ) { pageIndex ->
      val page = pages[pageIndex]
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier.size(148.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(page.accent.copy(alpha = 0.28f), Color.Transparent),
              ),
              radius = size.minDimension / 2f,
            )
            drawCircle(
              color = page.accent.copy(alpha = 0.55f),
              radius = size.minDimension / 2.4f,
              style = Stroke(width = 3.dp.toPx()),
              center = Offset(size.width / 2f, size.height / 2f),
            )
          }
          Surface(
            color = SurfaceElevated,
            shape = CircleShape,
            modifier = Modifier.size(84.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = page.icon,
                contentDescription = null,
                tint = page.accent,
                modifier = Modifier.size(44.dp),
              )
            }
          }
        }

        Spacer(Modifier.height(20.dp))
        NeonBadge(text = page.badge, color = page.accent)
        Spacer(Modifier.height(12.dp))
        Text(
          text = VuzStrings.t(language, page.titleVi, page.titleEn),
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
          text = VuzStrings.t(language, page.descVi, page.descEn),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))

        CyberCard(accentColor = page.accent.copy(alpha = 0.5f)) {
          val bullets = if (language == AppLanguage.VI) page.highlightsVi else page.highlightsEn
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            bullets.forEach { bullet ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = page.accent,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = bullet,
                  style = MaterialTheme.typography.bodySmall,
                  color = TextPrimary,
                )
              }
            }
          }
        }
      }
    }

    // Page Indicators
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(vertical = 14.dp),
    ) {
      repeat(pages.size) { idx ->
        val selected = pagerState.currentPage == idx
        Box(
          modifier = Modifier
            .height(8.dp)
            .width(if (selected) 26.dp else 8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) NeonCyan else SurfaceBorder),
        )
      }
    }

    val isLast = pagerState.currentPage == pages.lastIndex
    Button(
      onClick = {
        if (isLast) {
          onFinish()
        } else {
          scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp)
        .height(52.dp)
        .testTag("onboarding_primary_button"),
      colors = ButtonDefaults.buttonColors(
        containerColor = if (isLast) NeonCyan else ElectricPurple,
        contentColor = if (isLast) ObsidianBg else TextPrimary,
      ),
    ) {
      Text(
        text = if (isLast) {
          VuzStrings.t(language, "Bắt đầu sử dụng Vuz Tool", "Start Using Vuz Tool")
        } else {
          VuzStrings.t(language, "Tiếp tục", "Next")
        },
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.width(8.dp))
      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
  }
}
