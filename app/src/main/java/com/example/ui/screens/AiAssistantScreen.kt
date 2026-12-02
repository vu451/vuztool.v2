package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.AiKeyConfigEntity
import com.example.data.local.AiMessageEntity
import com.example.data.model.AiMode
import com.example.data.model.AiProvider
import com.example.data.model.AppLanguage
import com.example.tools.ToolDefinitions
import com.example.ui.components.CyberCard
import com.example.ui.components.NeonBadge
import com.example.ui.components.RiskBadge
import com.example.ui.theme.*

@Composable
fun AiAssistantScreen(
  language: AppLanguage,
  aiConfigs: List<AiKeyConfigEntity>,
  messages: List<AiMessageEntity>,
  isSending: Boolean,
  streamingText: String?,
  isOnline: Boolean,
  prefillPrompt: String?,
  onConsumePrefill: () -> Unit,
  onSendMessage: (AiMode, String) -> Unit,
  onApproveAgentTool: (AiMessageEntity) -> Unit,
  onClearChat: () -> Unit,
  onSaveProvider: (AiProvider, String?, String, String, Boolean, Boolean) -> Unit,
  onTestProvider: (String) -> Unit,
) {
  var mode by remember { mutableStateOf(AiMode.CHAT) }
  var input by remember { mutableStateOf("") }
  var showByokSheet by remember { mutableStateOf(false) }

  LaunchedEffect(prefillPrompt) {
    if (!prefillPrompt.isNullOrBlank()) {
      input = prefillPrompt
      onConsumePrefill()
    }
  }

  val activeDefault = aiConfigs.firstOrNull { it.isDefault }
    ?: aiConfigs.firstOrNull { it.providerId == AiProvider.FIREBASE_AI.id }
  val fallback = aiConfigs.firstOrNull { it.isFallback }
  val primaryProvider = AiProvider.fromId(activeDefault?.providerId ?: AiProvider.FIREBASE_AI.id)

  val quickTemplates = listOf(
    VuzStrings.t(language, "Tóm tắt nội dung sau:", "Summarize the following:") to VuzStrings.t(language, "Tóm tắt", "Summarize"),
    VuzStrings.t(language, "Giải thích dễ hiểu cho người mới:", "Explain simply for beginners:") to VuzStrings.t(language, "Học tập", "Explain"),
    VuzStrings.t(language, "Lập kế hoạch 5 bước cho:", "Create a 5-step plan for:") to VuzStrings.t(language, "Lập kế hoạch", "Plan"),
    VuzStrings.t(language, "Hướng dẫn dùng công cụ Vuz để kiểm tra DNS và SSL", "Guide me on using Vuz DNS and SSL tools") to VuzStrings.t(language, "Hướng dẫn Tool", "Tool Guide"),
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianBg)
      .padding(horizontal = 16.dp),
  ) {
    Spacer(Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "AI HUB • FIREBASE AI & BYOK",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        Text(
          text = "${primaryProvider.displayName} (${activeDefault?.selectedModel ?: primaryProvider.defaultModel})" +
            if (fallback != null) " • Fallback: ${fallback.providerId.uppercase()}" else "",
          style = MaterialTheme.typography.labelSmall,
          color = NeonCyan,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(
          onClick = { showByokSheet = true },
          modifier = Modifier.heightIn(min = 48.dp).testTag("ai_byok_settings_button"),
          contentPadding = PaddingValues(horizontal = 10.dp),
        ) {
          Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElectricPurple)
          Spacer(Modifier.width(4.dp))
          Text("AI / BYOK", color = ElectricPurple)
        }
        IconButton(onClick = onClearChat, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat", tint = TextSecondary)
        }
      }
    }

    // Network & API Cost Transparency Notice
    Spacer(Modifier.height(6.dp))
    Surface(
      color = SurfaceDark,
      shape = RoundedCornerShape(10.dp),
      border = BorderStroke(
        1.dp,
        when {
          primaryProvider == AiProvider.LOCAL -> EmeraldSuccess.copy(alpha = 0.45f)
          !isOnline -> AmberWarning.copy(alpha = 0.55f)
          primaryProvider == AiProvider.FIREBASE_AI -> NeonCyan.copy(alpha = 0.4f)
          else -> ElectricPurple.copy(alpha = 0.45f)
        },
      ),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = if (primaryProvider == AiProvider.LOCAL) Icons.Filled.OfflineBolt else if (isOnline) Icons.Filled.Cloud else Icons.Filled.CloudOff,
          contentDescription = null,
          tint = if (primaryProvider == AiProvider.LOCAL || isOnline) NeonCyan else AmberWarning,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = when {
            primaryProvider == AiProvider.LOCAL -> VuzStrings.t(
              language,
              "Đang dùng Local Engine (Ngoại tuyến • Miễn phí).",
              "Using Local Engine (Offline • Free).",
            )
            !isOnline -> VuzStrings.t(
              language,
              "Đang ngoại tuyến — AI đám mây cần Internet (hoặc tự chuyển Local).",
              "Offline — Cloud AI requires Internet (or falls back to Local).",
            )
            primaryProvider == AiProvider.FIREBASE_AI -> VuzStrings.t(
              language,
              "Firebase AI (Gemini • Không cần API Key • Cần Internet, tuân theo hạn mức Firebase).",
              "Firebase AI (Gemini • Zero API Key • Requires Internet, subject to Firebase quota).",
            )
            else -> VuzStrings.t(
              language,
              "Đang dùng BYOK (${primaryProvider.displayName}) — Cần Internet & có thể phát sinh phí API của bạn.",
              "Using BYOK (${primaryProvider.displayName}) — Requires Internet & uses your own API billing.",
            )
          },
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
    }

    Spacer(Modifier.height(8.dp))
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      AiMode.entries.forEachIndexed { idx, m ->
        SegmentedButton(
          selected = mode == m,
          onClick = { mode = m },
          shape = SegmentedButtonDefaults.itemShape(index = idx, count = AiMode.entries.size),
          label = { Text(if (language == AppLanguage.VI) m.labelVi else m.labelEn) },
        )
      }
    }

    Spacer(Modifier.height(6.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(quickTemplates) { (promptPrefix, chipLabel) ->
        AssistChip(
          onClick = { input = if (input.isBlank()) "$promptPrefix " else "$promptPrefix $input" },
          label = { Text(chipLabel, style = MaterialTheme.typography.labelSmall) },
        )
      }
    }

    Spacer(Modifier.height(6.dp))
    LazyColumn(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(vertical = 8.dp),
    ) {
      if (messages.isEmpty() && streamingText == null) {
        item {
          CyberCard(accentColor = NeonCyan) {
            Text(
              text = VuzStrings.t(
                language,
                "Hỏi đáp thường ngày, tóm tắt văn bản, lập kế hoạch, giải thích bài học, tạo lệnh Termux/Python hoặc nhờ Agent chạy công cụ (có xác nhận an toàn).",
                "Ask everyday questions, summarize text, plan tasks, study concepts, build Termux/Python commands, or run risk-gated Agent tools.",
              ),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      }

      items(messages, key = { it.id }) { msg ->
        val isUser = msg.role == "user"
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = if (isUser) SurfaceElevated else SurfaceDark,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(
            1.dp,
            if (isUser) ElectricPurple.copy(alpha = 0.5f) else NeonCyan.copy(alpha = 0.35f),
          ),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              NeonBadge(
                text = if (isUser) "YOU (${msg.mode})" else "${msg.providerUsed.ifBlank { "AI" }} • ${msg.mode}",
                color = if (isUser) ElectricPurple else NeonCyan,
              )
              if (msg.tokensUsed > 0) {
                Text("${msg.tokensUsed} tok", style = MaterialTheme.typography.labelSmall, color = TextMuted)
              }
            }
            Spacer(Modifier.height(6.dp))
            Text(
              text = msg.content,
              style = if (msg.mode == AiMode.TERMINAL.name && !isUser) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium,
              color = if (msg.mode == AiMode.TERMINAL.name && !isUser) EmeraldSuccess else TextPrimary,
            )

            // Agent Proposed Tool Card (Risk-Gated Execution)
            val proposedId = msg.proposedToolId
            if (proposedId != null && !msg.toolExecuted) {
              val def = ToolDefinitions.find(proposedId)
              if (def != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                  color = ObsidianBg,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Filled.Build, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(16.dp))
                      Text(
                        text = if (language == AppLanguage.VI) def.nameVi else def.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                      )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                      RiskBadge(def.risk, language)
                      Text(msg.proposedParamsJson ?: "{}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                      onClick = { onApproveAgentTool(msg) },
                      colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg),
                      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                      Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(6.dp))
                      Text(VuzStrings.t(language, "Xác nhận & chạy công cụ", "Approve & Execute Tool"))
                    }
                  }
                }
              }
            }
          }
        }
      }

      if (!streamingText.isNullOrBlank()) {
        item(key = "streaming_chunk") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceDark,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              NeonBadge(text = "Firebase AI • LIVE", color = NeonCyan)
              Spacer(Modifier.height(6.dp))
              Text(text = streamingText, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
          }
        }
      }
    }

    if (isSending) {
      LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = NeonCyan)
      Spacer(Modifier.height(6.dp))
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 12.dp, top = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        placeholder = {
          Text(
            when (mode) {
              AiMode.CHAT -> VuzStrings.t(language, "Hỏi trợ lý AI...", "Ask AI assistant...")
              AiMode.TERMINAL -> VuzStrings.t(language, "Yêu cầu lệnh Termux/Python...", "Describe Termux/Python command...")
              AiMode.AGENT -> VuzStrings.t(language, "Giao tác vụ cho Agent...", "Assign task to Agent...")
            }
          )
        },
        maxLines = 3,
        modifier = Modifier.weight(1f).testTag("ai_chat_input"),
      )
      FilledIconButton(
        onClick = {
          val msg = input
          input = ""
          onSendMessage(mode, msg)
        },
        enabled = !isSending && input.isNotBlank(),
        modifier = Modifier.size(52.dp).testTag("ai_chat_send"),
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = NeonCyan, contentColor = ObsidianBg),
      ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
      }
    }
  }

  if (showByokSheet) {
    ByokSettingsDialog(
      language = language,
      configs = aiConfigs,
      onDismiss = { showByokSheet = false },
      onSave = onSaveProvider,
      onTest = onTestProvider,
    )
  }
}

@Composable
private fun ByokSettingsDialog(
  language: AppLanguage,
  configs: List<AiKeyConfigEntity>,
  onDismiss: () -> Unit,
  onSave: (AiProvider, String?, String, String, Boolean, Boolean) -> Unit,
  onTest: (String) -> Unit,
) {
  var selectedProvider by remember { mutableStateOf(AiProvider.FIREBASE_AI) }
  val cfg = configs.firstOrNull { it.providerId == selectedProvider.id }

  var newApiKey by remember(selectedProvider) { mutableStateOf("") }
  var model by remember(selectedProvider, cfg) { mutableStateOf(cfg?.selectedModel ?: selectedProvider.defaultModel) }
  var baseUrl by remember(selectedProvider, cfg) { mutableStateOf(cfg?.baseUrl ?: selectedProvider.defaultBaseUrl) }
  var setDefault by remember(selectedProvider, cfg) { mutableStateOf(cfg?.isDefault ?: false) }
  var setFallback by remember(selectedProvider, cfg) { mutableStateOf(cfg?.isFallback ?: false) }
  var showKey by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceDark,
    title = {
      Text(VuzStrings.t(language, "Cấu hình AI & BYOK", "AI Providers & BYOK"), color = TextPrimary)
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 480.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          VuzStrings.t(
            language,
            "Firebase AI dùng App Check, không cần khóa API. Các khóa BYOK cá nhân được mã hóa AES-256-GCM trong Android Keystore.",
            "Firebase AI works without an API key via App Check. Personal BYOK keys are encrypted via AES-256-GCM in Android Keystore.",
          ),
          style = MaterialTheme.typography.bodySmall,
          color = EmeraldSuccess,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          AiProvider.entries.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              pair.forEach { p ->
                val pCfg = configs.firstOrNull { it.providerId == p.id }
                FilterChip(
                  selected = selectedProvider == p,
                  onClick = { selectedProvider = p },
                  label = {
                    val mark = if (pCfg?.isDefault == true) "★ " else ""
                    Text("$mark${p.displayName}", maxLines = 1)
                  },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        if (cfg != null) {
          Text(
            text = "Key: ${cfg.keyMask.ifBlank { if (selectedProvider == AiProvider.FIREBASE_AI) "App Check" else "(none)" }} • Tokens: ${cfg.promptTokens + cfg.completionTokens}",
            style = MaterialTheme.typography.labelSmall,
            color = NeonCyan,
          )
          if (cfg.testStatus.isNotBlank()) {
            Text(text = cfg.testStatus, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          }
        }

        if (selectedProvider != AiProvider.LOCAL && selectedProvider != AiProvider.FIREBASE_AI) {
          OutlinedTextField(
            value = newApiKey,
            onValueChange = { newApiKey = it },
            label = { Text(VuzStrings.t(language, "Nhập khóa API mới (để trống = giữ nguyên)", "New API Key (blank = keep existing)")) },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { showKey = !showKey }) {
                Icon(if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Toggle key")
              }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        OutlinedTextField(
          value = model,
          onValueChange = { model = it },
          label = { Text("Model ID") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        val presets = when (selectedProvider) {
          AiProvider.FIREBASE_AI -> listOf("gemini-3.8-flash", "gemini-3.5-flash-lite")
          AiProvider.GEMINI -> listOf("gemini-2.5-flash", "gemini-2.5-pro")
          AiProvider.OPENAI -> listOf("gpt-4o-mini", "gpt-4o")
          AiProvider.CLAUDE -> listOf("claude-3-5-sonnet-latest", "claude-3-5-haiku-latest")
          AiProvider.DEEPSEEK -> listOf("deepseek-chat", "deepseek-reasoner")
          AiProvider.CUSTOM_OPENAI -> listOf("gpt-4o-mini", "llama-3.3-70b-versatile")
          AiProvider.LOCAL -> listOf("llama3.2", "qwen2.5-coder")
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          presets.forEach { preset ->
            FilterChip(
              selected = model == preset,
              onClick = { model = preset },
              label = { Text(preset, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }

        if (selectedProvider == AiProvider.CUSTOM_OPENAI || selectedProvider == AiProvider.LOCAL) {
          OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("Base URL (HTTPS / localhost)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(
            checked = setDefault,
            onCheckedChange = {
              setDefault = it
              if (it) setFallback = false
            },
          )
          Text(VuzStrings.t(language, "Đặt làm mặc định (Primary)", "Set as Default (Primary)"), color = TextPrimary)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(
            checked = setFallback,
            onCheckedChange = {
              setFallback = it
              if (it) setDefault = false
            },
          )
          Text(VuzStrings.t(language, "Đặt làm dự phòng (Fallback)", "Set as Fallback"), color = TextPrimary)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { onTest(selectedProvider.id) },
            modifier = Modifier.weight(1f),
          ) {
            Text(VuzStrings.t(language, "Kiểm tra", "Test"))
          }
          if (selectedProvider != AiProvider.LOCAL && selectedProvider != AiProvider.FIREBASE_AI && !cfg?.keyMask.isNullOrBlank()) {
            OutlinedButton(
              onClick = {
                onSave(selectedProvider, "", model, baseUrl, setDefault, setFallback)
                newApiKey = ""
              },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseDanger),
            ) {
              Text(VuzStrings.t(language, "Xóa Key", "Delete Key"))
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = {
        onSave(
          selectedProvider,
          if (newApiKey.isBlank()) null else newApiKey,
          model,
          baseUrl,
          setDefault,
          setFallback,
        )
        newApiKey = ""
      }) {
        Text(VuzStrings.t(language, "Lưu cấu hình", "Save"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(VuzStrings.t(language, "Đóng", "Close"))
      }
    },
  )
}
