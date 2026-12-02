package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.CyberCard
import com.example.ui.components.LanguageToggleButton
import com.example.ui.components.NeonBadge
import com.example.ui.components.VuzLogoHeader
import com.example.ui.theme.*

private enum class AuthTab { LOGIN, REGISTER, RECOVER }

@Composable
fun AuthScreen(
  language: AppLanguage,
  superAdminExists: Boolean,
  onToggleLanguage: () -> Unit,
  onGoogleSignIn: () -> Unit,
  onContinueOffline: () -> Unit,
  onCreateSuperAdmin: (String, String) -> Unit,
  onLogin: (String, String) -> Unit,
  onRegisterFree: (String, String) -> Unit,
  onRecover: (String, String, String, () -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showSuperSetup by remember(superAdminExists) { mutableStateOf(false) }
  var showLocalAuth by remember { mutableStateOf(false) }
  var tab by remember { mutableStateOf(AuthTab.LOGIN) }

  var username by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var recoveryCode by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  var localError by remember { mutableStateOf<String?>(null) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBg)
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      VuzLogoHeader(subtitle = "DAILY • CLOUD • CYBER • AI")
      LanguageToggleButton(language = language, onToggle = onToggleLanguage)
    }

    Spacer(Modifier.height(16.dp))

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp)
        .height(150.dp)
        .clip(RoundedCornerShape(18.dp)),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_vuz_hero),
        contentDescription = "Vuz Tool Command Deck",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(ObsidianBg.copy(alpha = 0.45f))
          .padding(16.dp),
        contentAlignment = Alignment.BottomStart,
      ) {
        Column {
          NeonBadge(
            text = VuzStrings.t(language, "OFFLINE & ONLINE • FIREBASE • AI", "OFFLINE & ONLINE • FIREBASE • AI"),
            color = NeonCyan,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = VuzStrings.t(language, "Hệ sinh thái Vuz Tool", "Vuz Tool Ecosystem"),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }
      }
    }

    Spacer(Modifier.height(16.dp))

    // Primary Cloud / Offline Entry Card
    CyberCard(
      modifier = Modifier.widthIn(max = 560.dp),
      accentColor = NeonCyan,
    ) {
      Text(
        text = VuzStrings.t(language, "Bắt đầu nhanh", "Quick Access"),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = VuzStrings.t(
          language,
          "Đăng nhập Google để đồng bộ ghi chú, công việc và chi tiêu qua Firebase. Hoặc sử dụng ngay ở chế độ Ngoại tuyến.",
          "Sign in with Google to sync notes, tasks, and expenses with Firebase, or jump straight into Guest Offline Mode.",
        ),
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
      Spacer(Modifier.height(14.dp))
      Button(
        onClick = onGoogleSignIn,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_google_signin_button"),
        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianBg),
      ) {
        Icon(Icons.Filled.CloudDone, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(VuzStrings.t(language, "Đăng nhập với Google (Firebase Sync)", "Sign in with Google (Firebase Sync)"))
      }
      Spacer(Modifier.height(10.dp))
      OutlinedButton(
        onClick = onContinueOffline,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_guest_offline_button"),
      ) {
        Icon(Icons.Filled.OfflineBolt, contentDescription = null, tint = EmeraldSuccess)
        Spacer(Modifier.width(8.dp))
        Text(
          VuzStrings.t(language, "Tiếp tục Ngoại tuyến (Không cần đăng nhập)", "Continue Offline (No Login Required)"),
          color = EmeraldSuccess,
        )
      }
      Spacer(Modifier.height(8.dp))
      TextButton(
        onClick = { showLocalAuth = !showLocalAuth },
        modifier = Modifier.align(Alignment.CenterHorizontally).testTag("toggle_local_auth_button"),
      ) {
        Text(
          text = if (showLocalAuth) {
            VuzStrings.t(language, "Ẩn đăng nhập Vuz Local / Admin", "Hide Local / Admin Auth")
          } else {
            VuzStrings.t(language, "Đăng nhập Tài khoản Vuz Local / Admin", "Sign in to Local Vuz / Admin Account")
          },
          color = ElectricPurple,
        )
      }
    }

    if (showLocalAuth || !superAdminExists) {
      Spacer(Modifier.height(14.dp))
    }

    if (showLocalAuth && showSuperSetup && !superAdminExists) {
      CyberCard(
        modifier = Modifier.widthIn(max = 560.dp),
        accentColor = ElectricPurple,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ElectricPurple)
          Text(
            text = VuzStrings.setupSuperAdminTitle(language),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
          )
        }
        Spacer(Modifier.height(8.dp))
        Text(
          text = VuzStrings.setupSuperAdminDesc(language),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
          value = username,
          onValueChange = { username = it; localError = null },
          label = { Text(VuzStrings.usernameLabel(language)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("superadmin_username_input"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = password,
          onValueChange = { password = it; localError = null },
          label = { Text(VuzStrings.passwordLabel(language)) },
          singleLine = true,
          visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
              Icon(
                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = "Toggle password",
              )
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("superadmin_password_input"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = confirmPassword,
          onValueChange = { confirmPassword = it; localError = null },
          label = { Text(VuzStrings.confirmPasswordLabel(language)) },
          singleLine = true,
          visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          modifier = Modifier.fillMaxWidth().testTag("superadmin_confirm_input"),
        )
        localError?.let {
          Spacer(Modifier.height(8.dp))
          Text(text = it, color = RoseDanger, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Button(
          onClick = {
            if (password != confirmPassword) {
              localError = VuzStrings.t(language, "Hai mật khẩu không khớp.", "Passwords do not match.")
            } else {
              onCreateSuperAdmin(username, password)
            }
          },
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_superadmin_button"),
          colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
        ) {
          Icon(Icons.Filled.Security, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(VuzStrings.createSuperAdminBtn(language))
        }
        Spacer(Modifier.height(8.dp))
        TextButton(
          onClick = { showSuperSetup = false; tab = AuthTab.REGISTER },
          modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
          Text(VuzStrings.t(language, "Hoặc đăng ký tài khoản User miễn phí", "Or register a Free User account"), color = NeonCyan)
        }
      }
    } else if (showLocalAuth) {
      CyberCard(
        modifier = Modifier.widthIn(max = 560.dp),
        accentColor = NeonCyan,
      ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          val tabs = listOf(
            AuthTab.LOGIN to VuzStrings.signInBtn(language),
            AuthTab.REGISTER to VuzStrings.t(language, "Đăng ký", "Register"),
            AuthTab.RECOVER to VuzStrings.t(language, "Khôi phục", "Recover"),
          )
          tabs.forEachIndexed { idx, (item, label) ->
            SegmentedButton(
              selected = tab == item,
              onClick = { tab = item; localError = null },
              shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
              label = { Text(label, maxLines = 1) },
            )
          }
        }
        Spacer(Modifier.height(14.dp))
        Text(
          text = when (tab) {
            AuthTab.LOGIN -> VuzStrings.loginTitle(language)
            AuthTab.REGISTER -> VuzStrings.registerTitle(language)
            AuthTab.RECOVER -> VuzStrings.recoverAccountTitle(language)
          },
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
          value = username,
          onValueChange = { username = it; localError = null },
          label = { Text(VuzStrings.usernameLabel(language)) },
          leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("auth_username_input"),
        )
        Spacer(Modifier.height(10.dp))
        if (tab == AuthTab.RECOVER) {
          OutlinedTextField(
            value = recoveryCode,
            onValueChange = { recoveryCode = it; localError = null },
            label = { Text(VuzStrings.recoveryCodeLabel(language)) },
            leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(10.dp))
        }
        OutlinedTextField(
          value = password,
          onValueChange = { password = it; localError = null },
          label = {
            Text(if (tab == AuthTab.RECOVER) VuzStrings.newPasswordLabel(language) else VuzStrings.passwordLabel(language))
          },
          leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
          trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
              Icon(
                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = "Toggle password",
              )
            }
          },
          singleLine = true,
          visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
        )
        if (tab == AuthTab.REGISTER) {
          Spacer(Modifier.height(10.dp))
          OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; localError = null },
            label = { Text(VuzStrings.confirmPasswordLabel(language)) },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().testTag("auth_confirm_input"),
          )
        }
        localError?.let {
          Spacer(Modifier.height(8.dp))
          Text(text = it, color = RoseDanger, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Button(
          onClick = {
            when (tab) {
              AuthTab.LOGIN -> onLogin(username, password)
              AuthTab.REGISTER -> {
                if (password != confirmPassword) {
                  localError = VuzStrings.t(language, "Hai mật khẩu không khớp.", "Passwords do not match.")
                } else {
                  onRegisterFree(username, password)
                }
              }
              AuthTab.RECOVER -> {
                onRecover(username, recoveryCode, password) { tab = AuthTab.LOGIN }
              }
            }
          },
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_submit_button"),
        ) {
          Text(
            when (tab) {
              AuthTab.LOGIN -> VuzStrings.signInBtn(language)
              AuthTab.REGISTER -> VuzStrings.registerBtn(language)
              AuthTab.RECOVER -> VuzStrings.t(language, "Đặt lại mật khẩu", "Reset Password")
            }
          )
        }
        if (!superAdminExists) {
          Spacer(Modifier.height(8.dp))
          TextButton(
            onClick = { showSuperSetup = true },
            modifier = Modifier.align(Alignment.CenterHorizontally),
          ) {
            Text(VuzStrings.t(language, "Khởi tạo Super Admin đầu tiên", "Bootstrap initial Super Admin"), color = ElectricPurple)
          }
        }
      }
    }
  }
}
