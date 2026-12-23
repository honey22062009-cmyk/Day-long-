package dev.ubs.assistant

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Typography
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

private val Ink = Color(0xFF080A08)
private val SidebarInk = Color(0xFF101410)
private val Panel = Color(0xFF151A16)
private val PanelRaised = Color(0xFF1F271F)
private val Line = Color(0xFF303B31)
private val Accent = Color(0xFFC9F28F)
private val MainText = Color(0xFFF2F6EF)
private val Muted = Color(0xFF9BA69B)
private val Warning = Color(0xFFF0BD78)
private val Green = Color(0xFFA8E39A)

private val UbsTypography = Typography().let { base ->
    val sans = FontFamily.SansSerif
    base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = sans),
        displayMedium = base.displayMedium.copy(fontFamily = sans),
        displaySmall = base.displaySmall.copy(fontFamily = sans),
        headlineLarge = base.headlineLarge.copy(fontFamily = sans),
        headlineMedium = base.headlineMedium.copy(fontFamily = sans),
        headlineSmall = base.headlineSmall.copy(fontFamily = sans),
        titleLarge = base.titleLarge.copy(fontFamily = sans),
        titleMedium = base.titleMedium.copy(fontFamily = sans),
        titleSmall = base.titleSmall.copy(fontFamily = sans),
        bodyLarge = base.bodyLarge.copy(fontFamily = sans),
        bodyMedium = base.bodyMedium.copy(fontFamily = sans),
        bodySmall = base.bodySmall.copy(fontFamily = sans),
        labelLarge = base.labelLarge.copy(fontFamily = sans),
        labelMedium = base.labelMedium.copy(fontFamily = sans),
        labelSmall = base.labelSmall.copy(fontFamily = sans)
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 10, 8)
        window.navigationBarColor = android.graphics.Color.rgb(8, 10, 8)
        setContent { UBSApp() }
    }
}

@Composable
private fun UBSApp() {
    var entered by rememberSaveable { mutableStateOf(false) }
    AnimatedContent(
        targetState = entered,
        transitionSpec = {
            if (targetState) {
                (fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.985f, animationSpec = tween(420))) togetherWith
                    fadeOut(tween(220))
            } else {
                fadeIn(tween(180)) togetherWith fadeOut(tween(180))
            }
        },
        label = "ubs-entry-transition"
    ) { ready ->
        if (ready) UBSWorkspace() else UBSSplashScreen { entered = true }
    }
}

@Composable
private fun UBSSplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.76f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        logoScale.animateTo(1.10f, spring(dampingRatio = 0.56f, stiffness = 280f))
        logoScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 330f))
        ringProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        delay(100)
        titleAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
        subtitleAlpha.animateTo(1f, tween(260))
        delay(760)
        onFinished()
    }

    Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0xFF182319), Ink)))) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.25f
            drawCircle(color = Accent.copy(alpha = 0.055f), radius = radius * 1.55f)
            drawCircle(color = Accent.copy(alpha = 0.28f * ringProgress.value), radius = radius * ringProgress.value, style = Stroke(width = 2.dp.toPx()))
        }
        Column(
            Modifier.align(Alignment.Center).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                Modifier.size(116.dp)
                    .graphicsLayer(alpha = logoAlpha.value, scaleX = logoScale.value, scaleY = logoScale.value)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(Accent, Color(0xFF88A96F))))
                    .border(1.dp, Accent.copy(alpha = 0.55f), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("U", color = Ink, fontSize = 72.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "UBS", color = MainText, fontSize = 36.sp, fontWeight = FontWeight.Black, letterSpacing = 8.sp,
                modifier = Modifier.graphicsLayer(alpha = titleAlpha.value, translationY = (1f - titleAlpha.value) * 12f)
            )
            Text(
                "UNIFIED BRAIN SYSTEM", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.2.sp,
                modifier = Modifier.graphicsLayer(alpha = subtitleAlpha.value, translationY = (1f - subtitleAlpha.value) * 8f)
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).background(Accent, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text("PRIVATE  ·  ON-DEVICE AI", color = Muted, fontSize = 9.sp, letterSpacing = 1.6.sp,
                    modifier = Modifier.graphicsLayer(alpha = subtitleAlpha.value))
            }
        }
    }
}

@Composable
private fun UBSWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val initialThreads = remember { LocalData.loadThreads(context) }
    val threads = remember { mutableStateListOf<ChatThread>().apply { addAll(initialThreads) } }
    var activeThreadId by rememberSaveable { mutableStateOf(initialThreads.firstOrNull()?.id.orEmpty()) }
    val initialMessages = remember { initialThreads.firstOrNull()?.messages.orEmpty() }
    val chat = remember { mutableStateListOf<ChatLine>().apply { addAll(initialMessages) } }
    val localLlm = remember { LocalLlm(context) }

    var activeTab by rememberSaveable { mutableStateOf("CHAT") }
    var input by rememberSaveable { mutableStateOf("") }
    var searchChats by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("Preparing your personal assistant…") }
    var busy by remember { mutableStateOf(false) }
    var streaming by remember { mutableStateOf(false) }
    var firstTokenReceived by remember { mutableStateOf(false) }
    var deepThink by rememberSaveable { mutableStateOf(false) }
    var useCpuOnly by rememberSaveable { mutableStateOf(LocalData.loadUseCpuOnly(context)) }
    var modelPath by remember { mutableStateOf(findModel(context)?.absolutePath) }
    var memoryText by rememberSaveable { mutableStateOf(LocalData.loadMemory(context)) }
    var memoryDraft by rememberSaveable { mutableStateOf(LocalData.loadMemory(context)) }
    var knowledge by remember { mutableStateOf(KnowledgeVault.list(context)) }
    var webContextEnabled by rememberSaveable { mutableStateOf(LocalData.loadWebContextEnabled(context)) }
    var updatesRepo by rememberSaveable { mutableStateOf(LocalData.loadUpdatesRepo(context)) }
    var updateStatus by rememberSaveable { mutableStateOf("Network access is used only to check and download app updates.") }
    var availableUpdate by remember { mutableStateOf<UpdateRelease?>(null) }
    var updateBusy by remember { mutableStateOf(false) }
    var modelSetupStep by rememberSaveable { mutableStateOf("IDLE") }
    var modelDownloadBytes by rememberSaveable { mutableStateOf(0L) }
    var modelDownloadTotalBytes by rememberSaveable { mutableStateOf(0L) }
    var modelDownloadSpeedBytesPerSecond by rememberSaveable { mutableStateOf(0L) }
    var lastProgressSampleMs by remember { mutableStateOf(0L) }
    var lastProgressSampleBytes by remember { mutableStateOf(0L) }
    var showMobileSidebar by rememberSaveable { mutableStateOf(false) }

    fun saveActiveThread() {
        val index = threads.indexOfFirst { it.id == activeThreadId }
        if (index < 0) return
        val old = threads[index]
        val firstPrompt = chat.firstOrNull { it.role == "user" }?.text.orEmpty()
        val title = if (old.title == "New chat" && firstPrompt.isNotBlank())
            firstPrompt.replace('\n', ' ').take(46) else old.title
        threads[index] = old.copy(title = title, updatedAt = System.currentTimeMillis(), messages = chat.toList())
        LocalData.saveThreads(context, threads.toList())
    }

    fun createNewChat() {
        saveActiveThread()
        val thread = ChatThread()
        threads.add(0, thread)
        activeThreadId = thread.id
        chat.clear()
        localLlm.newChat()
        LocalData.saveThreads(context, threads.toList())
        activeTab = "CHAT"
        showMobileSidebar = false
    }

    fun openChat(threadId: String) {
        val thread = threads.firstOrNull { it.id == threadId } ?: return
        saveActiveThread()
        activeThreadId = thread.id
        chat.clear()
        chat.addAll(thread.messages)
        localLlm.restoreChat(thread.messages, memoryText)
        activeTab = "CHAT"
        showMobileSidebar = false
    }

    fun startAutomaticModelSetup() {
        if (busy) return
        if (!ModelBootstrap.isWifiConnected(context)) {
            modelSetupStep = "WAITING_FOR_WIFI"
            status = "Connect to Wi-Fi before downloading the ${ModelBootstrap.APPROX_SIZE} Qwen3-4B model."
            return
        }
        scope.launch {
            busy = true
            modelSetupStep = "DOWNLOADING"
            modelDownloadBytes = 0L
            modelDownloadTotalBytes = 0L
            modelDownloadSpeedBytesPerSecond = 0L
            lastProgressSampleMs = 0L
            lastProgressSampleBytes = 0L
            try {
                status = "Starting download of ${ModelBootstrap.DISPLAY_NAME}…"
                val downloaded = ModelBootstrap.download(context) { received, total ->
                    val now = SystemClock.elapsedRealtime()
                    if (lastProgressSampleMs > 0L) {
                        val elapsed = (now - lastProgressSampleMs).coerceAtLeast(1L)
                        val delta = (received - lastProgressSampleBytes).coerceAtLeast(0L)
                        modelDownloadSpeedBytesPerSecond = delta * 1_000L / elapsed
                    }
                    lastProgressSampleMs = now
                    lastProgressSampleBytes = received
                    modelDownloadBytes = received
                    modelDownloadTotalBytes = total
                    val percent = if (total > 0L) (received * 100L / total).toInt().coerceIn(0, 100) else 0
                    status = if (total > 0L) {
                        "Downloading ${ModelBootstrap.DISPLAY_NAME} · $percent%"
                    } else {
                        "Downloading ${ModelBootstrap.DISPLAY_NAME} · ${formatBytes(received)}"
                    }
                }
                modelPath = downloaded.absolutePath
                modelSetupStep = "LOADING"
                status = "Download complete. Loading the model into memory…"
                status = localLlm.load(
                    downloaded.absolutePath,
                    useGpu = !useCpuOnly,
                    history = chat.toList(),
                    memory = memoryText
                )
                removeLegacyModel(context)
                modelSetupStep = "READY"
            } catch (error: Exception) {
                modelSetupStep = "ERROR"
                status = "Model setup failed: ${error.message ?: "unknown error"}"
            } finally {
                busy = false
            }
        }
    }

    val modelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            busy = true
            modelSetupStep = "IMPORTING"
            try {
                status = "Copying model into private storage…"
                val copied = copyModel(context, uri)
                modelPath = copied.absolutePath
                modelSetupStep = "LOADING"
                status = "Model imported. Loading it into memory…"
                status = localLlm.load(copied.absolutePath, useGpu = !useCpuOnly, history = chat.toList(), memory = memoryText)
                removeLegacyModel(context)
                modelSetupStep = "READY"
            } catch (error: Exception) {
                modelSetupStep = "ERROR"
                status = "Model import/load failed: ${error.message ?: "unknown error"}"
            } finally { busy = false }
        }
    }

    val knowledgePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { KnowledgeVault.importText(context, uri) }
                .onSuccess { title -> knowledge = KnowledgeVault.list(context); status = "Added '$title' to your private Knowledge Vault." }
                .onFailure { status = "Could not import file: ${it.message ?: "unknown error"}" }
        }
    }

    DisposableEffect(Unit) {
        onDispose { localLlm.close() }
    }

    LaunchedEffect(Unit) {
        val existing = modelPath?.let(::File)
        if (existing != null && existing.exists() && existing.length() > 1_500_000_000L) {
            busy = true
            modelSetupStep = "LOADING"
            status = "Loading your personal model into memory…"
            try {
                status = localLlm.load(existing.absolutePath, useGpu = !useCpuOnly, history = chat.toList(), memory = memoryText)
                removeLegacyModel(context)
                modelSetupStep = "READY"
            } catch (error: Exception) {
                modelSetupStep = "ERROR"
                status = "Model load failed: ${error.message ?: "unknown error"}"
            } finally {
                busy = false
            }
        } else if (!ModelBootstrap.isWifiConnected(context)) {
            modelSetupStep = "WAITING_FOR_WIFI"
            status = "Connect to Wi-Fi, then tap Set up model."
        } else {
            startAutomaticModelSetup()
        }
    }

    fun sendPrompt() {
        val prompt = input.trim()
        if (prompt.isBlank() || busy || !localLlm.isReady) return
        input = ""
        focus.clearFocus()
        chat.add(ChatLine(role = "user", text = prompt))
        val reply = ChatLine(role = "assistant", text = "")
        chat.add(reply)
        saveActiveThread()
        busy = true
        streaming = true
        firstTokenReceived = false

        scope.launch {
            try {
                val localNotes = KnowledgeVault.retrieve(context, prompt)
                val publicNotes = if (webContextEnabled) {
                    try {
                        WebContextSearch.retrieve(prompt)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        "Public web lookup unavailable: ${error.message ?: "network error"}"
                    }
                } else ""

                val notes = buildString {
                    if (localNotes.isNotBlank()) append("PRIVATE LOCAL NOTES\\n").append(localNotes)
                    if (publicNotes.isNotBlank()) {
                        if (isNotBlank()) append("\\n\\n")
                        append("PUBLIC WEB REFERENCE EXTRACTS\\n")
                            .append("These short Wikipedia extracts may be incomplete or outdated; verify important claims.\\n")
                            .append(publicNotes)
                    }
                }

                val output = StringBuilder()
                localLlm.chat(prompt, deep = deepThink, extraContext = notes).collect { chunk ->
                    firstTokenReceived = true
                    output.append(chunk)
                    replaceChatLine(chat, reply.id, output.toString())
                }
                status = when {
                    localLlm.lastTurnStopped -> "Generation stopped."
                    webContextEnabled -> "Answered locally with optional public reference context."
                    else -> "Answered on this tablet. Chat text was not sent to a cloud AI model."
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                replaceChatLine(chat, reply.id, "UBS couldn't answer: ${error.message ?: "unknown error"}")
                status = "Local model error: ${error.message ?: "unknown error"}"
                // Preserve the transcript and rebuild the native conversation after a failed turn.
                runCatching { localLlm.restoreChat(chat.dropLast(1), memoryText) }
            } finally {
                saveActiveThread()
                streaming = false
                busy = false
            }
        }
    }

    fun changeCpuOnly(enabled: Boolean) {
        useCpuOnly = enabled
        LocalData.saveUseCpuOnly(context, enabled)
        val file = modelPath?.let(::File) ?: return
        if (!localLlm.isReady || !file.exists() || busy) return
        scope.launch {
            busy = true
            status = if (enabled) "Switching to CPU backend…" else "Trying GPU backend…"
            try {
                status = localLlm.load(
                    file.absolutePath,
                    useGpu = !enabled,
                    history = chat.toList(),
                    memory = memoryText
                )
            } catch (error: Exception) {
                status = "Backend change failed: ${error.message ?: "unknown error"}"
                runCatching { localLlm.newChat() }
            } finally {
                busy = false
            }
        }
    }

    fun checkForUpdates() {
        scope.launch {
            updateBusy = true
            availableUpdate = null
            updateStatus = "Checking published UBS releases…"
            try {
                LocalData.saveUpdatesRepo(context, updatesRepo)
                when (val result = AppUpdater.checkLatest(updatesRepo, BuildConfig.VERSION_CODE)) {
                    UpdateCheckResult.NoPublishedRelease -> {
                        updateStatus = "No signed Release has been published yet. Debug builds are Actions artifacts, not in-app updates."
                    }
                    UpdateCheckResult.UpToDate -> {
                        updateStatus = "UBS ${BuildConfig.VERSION_NAME} is the latest published release."
                    }
                    is UpdateCheckResult.Available -> {
                        availableUpdate = result.release
                        updateStatus = "UBS ${result.release.versionName} is available."
                    }
                }
            } catch (error: Exception) {
                updateStatus = error.message ?: "Could not check for updates."
            } finally {
                updateBusy = false
            }
        }
    }

    fun downloadAndInstallUpdate() {
        val release = availableUpdate ?: return
        if (!AppUpdater.canInstallPackages(context)) {
            AppUpdater.openInstallPermissionSettings(context)
            updateStatus = "Allow UBS to install updates, then tap Update again."
            return
        }
        scope.launch {
            updateBusy = true
            updateStatus = "Downloading and verifying UBS ${release.versionName}…"
            try {
                val apk = AppUpdater.downloadVerified(context, release)
                updateStatus = "Checksum verified. Opening Android's update installer…"
                AppUpdater.installUpdate(context, apk)
            } catch (error: Exception) {
                updateStatus = error.message ?: "Update failed."
            } finally { updateBusy = false }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, onPrimary = Ink, background = Ink,
            surface = Panel, onSurface = MainText, secondary = Green
        ),
        typography = UbsTypography
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Ink)) {
            val wideLayout = maxWidth >= 620.dp
            if (wideLayout) {
                Row(Modifier.fillMaxSize()) {
                    Sidebar(
                        threads = threads, activeThreadId = activeThreadId, activeTab = activeTab,
                        search = searchChats, onSearchChange = { searchChats = it },
                        onNewChat = { if (!busy) createNewChat() },
                        newChatEnabled = !busy,
                        onOpenChat = { if (!busy) openChat(it) }, onNavigate = { activeTab = it },
                        modifier = Modifier.width(246.dp).fillMaxHeight()
                    )
                    Box(Modifier.width(1.dp).fillMaxHeight().background(Line))
                    MainWorkspace(
                        activeTab = activeTab, chat = chat, input = input, onInputChange = { input = it },
                        onSend = { sendPrompt() }, busy = busy,
                        streaming = streaming, firstTokenReceived = firstTokenReceived,
                        onStop = { localLlm.stop(); status = "Stopping generation…" },
                        deepThink = deepThink, onDeepThinkChange = { deepThink = it },
                        onSetupModel = { startAutomaticModelSetup() },
                        title = threads.firstOrNull { it.id == activeThreadId }?.title ?: "New chat",
                        status = status, localReady = localLlm.isReady, modelSetupStep = modelSetupStep, modelDownloadBytes = modelDownloadBytes, modelDownloadTotalBytes = modelDownloadTotalBytes, modelDownloadSpeedBytesPerSecond = modelDownloadSpeedBytesPerSecond,
                        voiceStatus = "Native speech-to-speech is not included in this build.",
                        webContextEnabled = webContextEnabled,
                        onWebContextChange = { enabled -> webContextEnabled = enabled; LocalData.saveWebContextEnabled(context, enabled) },
                        knowledge = knowledge,
                        onImportKnowledge = { knowledgePicker.launch(arrayOf("text/plain", "text/markdown", "application/json", "text/*")) },
                        onDeleteKnowledge = { id -> KnowledgeVault.remove(context, id); knowledge = KnowledgeVault.list(context) },
                        memoryDraft = memoryDraft, onMemoryDraft = { memoryDraft = it },
                        onSaveMemory = {
                            memoryText = memoryDraft; LocalData.saveMemory(context, memoryText)
                            localLlm.restoreChat(chat.toList(), memoryText)
                            status = "Personal memory saved on this device."
                        },
                        onClearMemory = {
                            memoryDraft = ""; memoryText = ""; LocalData.saveMemory(context, "")
                            localLlm.restoreChat(chat.toList(), "")
                            status = "Personal memory cleared."
                        },
                        modelPath = modelPath, onImportModel = { modelPicker.launch(arrayOf("*/*")) },
                        onLoadModel = {
                            val file = modelPath?.let(::File)
                            if (file == null || !file.exists()) status = "Import a compatible .litertlm model first."
                            else scope.launch {
                                busy = true; status = "Loading local model into memory…"
                                modelSetupStep = "LOADING"
                                try {
                                    status = localLlm.load(file.absolutePath, useGpu = !useCpuOnly, history = chat.toList(), memory = memoryText)
                                    removeLegacyModel(context)
                                    modelSetupStep = "READY"
                                } catch (error: Exception) {
                                    modelSetupStep = "ERROR"
                                    status = "Local model load failed: ${error.message ?: "unknown error"}"
                                } finally { busy = false }
                            }
                        },
                        ramGb = totalRamGb(context),
                        useCpuOnly = useCpuOnly, onCpuOnlyChange = { changeCpuOnly(it) },
                        engineBackend = localLlm.backend,
                        engineLoadTimeMs = localLlm.lastLoadTimeMs,
                        firstTokenTimeMs = localLlm.lastTimeToFirstTokenMs,
                        responseTimeMs = localLlm.lastResponseTimeMs,
                        responseWordCount = localLlm.lastResponseWordCount,
                        updatesRepo = updatesRepo, onUpdatesRepo = { updatesRepo = it },
                        updateStatus = updateStatus, updateBusy = updateBusy, availableUpdate = availableUpdate,
                        onCheckUpdates = { checkForUpdates() }, onInstallUpdate = { downloadAndInstallUpdate() }
                    )
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().height(54.dp).background(SidebarInk).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("UBS", color = MainText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                        Spacer(Modifier.weight(1f))
                        Text("PERSONAL", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        TextButton(onClick = { showMobileSidebar = !showMobileSidebar }) { Text("☰", color = MainText, fontSize = 20.sp) }
                    }
                    AnimatedVisibility(showMobileSidebar) {
                        Sidebar(
                            threads = threads, activeThreadId = activeThreadId, activeTab = activeTab,
                            search = searchChats, onSearchChange = { searchChats = it },
                            onNewChat = { if (!busy) createNewChat() },
                        newChatEnabled = !busy, onOpenChat = { if (!busy) openChat(it) },
                            onNavigate = { activeTab = it; showMobileSidebar = false },
                            modifier = Modifier.fillMaxWidth().height(360.dp)
                        )
                    }
                    MainWorkspace(
                        activeTab = activeTab, chat = chat, input = input, onInputChange = { input = it },
                        onSend = { sendPrompt() }, busy = busy,
                        streaming = streaming, firstTokenReceived = firstTokenReceived,
                        onStop = { localLlm.stop(); status = "Stopping generation…" },
                        deepThink = deepThink, onDeepThinkChange = { deepThink = it },
                        onSetupModel = { startAutomaticModelSetup() },
                        title = threads.firstOrNull { it.id == activeThreadId }?.title ?: "New chat",
                        status = status, localReady = localLlm.isReady, modelSetupStep = modelSetupStep, modelDownloadBytes = modelDownloadBytes, modelDownloadTotalBytes = modelDownloadTotalBytes, modelDownloadSpeedBytesPerSecond = modelDownloadSpeedBytesPerSecond,
                        voiceStatus = "Native speech-to-speech is not included in this build.",
                        webContextEnabled = webContextEnabled,
                        onWebContextChange = { enabled -> webContextEnabled = enabled; LocalData.saveWebContextEnabled(context, enabled) },
                        knowledge = knowledge,
                        onImportKnowledge = { knowledgePicker.launch(arrayOf("text/plain", "text/markdown", "application/json", "text/*")) },
                        onDeleteKnowledge = { id -> KnowledgeVault.remove(context, id); knowledge = KnowledgeVault.list(context) },
                        memoryDraft = memoryDraft, onMemoryDraft = { memoryDraft = it },
                        onSaveMemory = {
                            memoryText = memoryDraft; LocalData.saveMemory(context, memoryText)
                            localLlm.restoreChat(chat.toList(), memoryText)
                            status = "Personal memory saved on this device."
                        },
                        onClearMemory = {
                            memoryDraft = ""; memoryText = ""; LocalData.saveMemory(context, "")
                            localLlm.restoreChat(chat.toList(), "")
                            status = "Personal memory cleared."
                        },
                        modelPath = modelPath, onImportModel = { modelPicker.launch(arrayOf("*/*")) },
                        onLoadModel = {
                            val file = modelPath?.let(::File)
                            if (file == null || !file.exists()) status = "Import a compatible .litertlm model first."
                            else scope.launch {
                                busy = true; status = "Loading local model into memory…"
                                modelSetupStep = "LOADING"
                                try {
                                    status = localLlm.load(file.absolutePath, useGpu = !useCpuOnly, history = chat.toList(), memory = memoryText)
                                    removeLegacyModel(context)
                                    modelSetupStep = "READY"
                                } catch (error: Exception) {
                                    modelSetupStep = "ERROR"
                                    status = "Local model load failed: ${error.message ?: "unknown error"}"
                                } finally { busy = false }
                            }
                        },
                        ramGb = totalRamGb(context),
                        useCpuOnly = useCpuOnly, onCpuOnlyChange = { changeCpuOnly(it) },
                        engineBackend = localLlm.backend,
                        engineLoadTimeMs = localLlm.lastLoadTimeMs,
                        firstTokenTimeMs = localLlm.lastTimeToFirstTokenMs,
                        responseTimeMs = localLlm.lastResponseTimeMs,
                        responseWordCount = localLlm.lastResponseWordCount,
                        updatesRepo = updatesRepo, onUpdatesRepo = { updatesRepo = it },
                        updateStatus = updateStatus, updateBusy = updateBusy, availableUpdate = availableUpdate,
                        onCheckUpdates = { checkForUpdates() }, onInstallUpdate = { downloadAndInstallUpdate() }
                    )
                }
            }
        }
    }
}

@Composable
private fun Sidebar(
    threads: List<ChatThread>, activeThreadId: String, activeTab: String,
    search: String, onSearchChange: (String) -> Unit,
    onNewChat: () -> Unit, onOpenChat: (String) -> Unit, onNavigate: (String) -> Unit,
    newChatEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val profileContext = LocalContext.current
    Column(modifier.background(Brush.verticalGradient(listOf(Color(0xFF171D17), SidebarInk, Color(0xFF0B100C)))).padding(horizontal = 14.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 8.dp, bottom = 18.dp)) {
            Box(Modifier.size(30.dp).background(Accent, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Text("U", color = Ink, fontWeight = FontWeight.Black, fontSize = 17.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text("UBS", color = MainText, fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 2.sp)
                Text("PERSONAL WORKSPACE", color = Muted, fontSize = 10.sp, letterSpacing = 0.6.sp)
            }
        }
        Button(onClick = onNewChat, enabled = newChatEnabled, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
            Text("＋", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(7.dp))
            Text("New chat", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = search, onValueChange = onSearchChange, modifier = Modifier.fillMaxWidth(),
            singleLine = true, placeholder = { Text("Search chats", color = Muted, fontSize = 14.sp) },
            leadingIcon = { Text("⌕", color = Muted, fontSize = 19.sp) },
            colors = textFieldColors(), shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(17.dp))
        Text("WORKSPACE", color = Muted, fontSize = 11.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 10.dp, bottom = 6.dp))
        SidebarItem("◉", "Chats", activeTab == "CHAT") { onNavigate("CHAT") }
        SidebarItem("◌", "Voice", activeTab == "VOICE") { onNavigate("VOICE") }
        SidebarItem("▤", "Knowledge", activeTab == "KNOWLEDGE") { onNavigate("KNOWLEDGE") }
        SidebarItem("◈", "Memory", activeTab == "MEMORY") { onNavigate("MEMORY") }
        SidebarItem("⌘", "Device actions", activeTab == "ACTIONS") { onNavigate("ACTIONS") }
        Spacer(Modifier.height(15.dp))
        Text("YOUR CHATS", color = Muted, fontSize = 11.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 10.dp, bottom = 7.dp))
        val visibleThreads = threads.filter { it.title.contains(search, ignoreCase = true) || search.isBlank() }
            .sortedByDescending { it.updatedAt }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            items(visibleThreads, key = { it.id }) { thread ->
                val selected = thread.id == activeThreadId && activeTab == "CHAT"
                Surface(
                    color = if (selected) PanelRaised else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenChat(thread.id) }
                ) {
                    Text(
                        thread.title.ifBlank { "New chat" }, color = if (selected) MainText else Muted,
                        fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)
                    )
                }
            }
            if (visibleThreads.isEmpty()) item { Text("No matching chats", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(10.dp)) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        Spacer(Modifier.height(8.dp))
        SidebarItem("⚙", "Settings", activeTab == "SETTINGS") { onNavigate("SETTINGS") }
        Spacer(Modifier.height(8.dp))
        val profileName = LocalData.loadProfileName(profileContext)
        Surface(
            color = if (activeTab == "PROFILE") Panel else Color.Transparent,
            shape = RoundedCornerShape(13.dp),
            modifier = Modifier.fillMaxWidth().clickable { onNavigate("PROFILE") }
        ) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(34.dp).background(PanelRaised, CircleShape), contentAlignment = Alignment.Center) {
                    Text(profileName.take(1).uppercase().ifBlank { "U" }, color = MainText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(profileName, color = MainText, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Personal profile", color = Muted, fontSize = 12.sp)
                }
                Text("›", color = Muted, fontSize = 20.sp)
            }
        }
        Text("v${BuildConfig.VERSION_NAME}", color = Muted, fontSize = 11.sp,
            modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 2.dp))
    }
}

@Composable
private fun SidebarItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    val itemColor by animateColorAsState(if (selected) Panel else Color.Transparent, tween(180), label = "sidebar-item-background")
    val contentColor by animateColorAsState(if (selected) MainText else Muted, tween(180), label = "sidebar-item-content")
    val iconColor by animateColorAsState(if (selected) Accent else Muted, tween(180), label = "sidebar-item-icon")
    Surface(
        color = itemColor,
        shape = RoundedCornerShape(11.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp).clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(horizontal = 11.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(18.dp).clip(CircleShape).background(if (selected) Accent else Color.Transparent))
            Spacer(Modifier.width(8.dp))
            Text(icon, color = iconColor, fontSize = 16.sp, modifier = Modifier.width(23.dp))
            Text(label, color = contentColor, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        }
    }
}

@Composable
private fun MainWorkspace(
    activeTab: String, chat: List<ChatLine>, input: String, onInputChange: (String) -> Unit, onSend: () -> Unit,
    busy: Boolean, streaming: Boolean, firstTokenReceived: Boolean, onStop: () -> Unit,
    deepThink: Boolean, onDeepThinkChange: (Boolean) -> Unit,
    onSetupModel: () -> Unit, title: String, status: String, localReady: Boolean,
    modelSetupStep: String, modelDownloadBytes: Long, modelDownloadTotalBytes: Long,
    modelDownloadSpeedBytesPerSecond: Long, voiceStatus: String,
    webContextEnabled: Boolean, onWebContextChange: (Boolean) -> Unit,
    knowledge: List<KnowledgeFile>, onImportKnowledge: () -> Unit, onDeleteKnowledge: (String) -> Unit,
    memoryDraft: String, onMemoryDraft: (String) -> Unit, onSaveMemory: () -> Unit, onClearMemory: () -> Unit,
    modelPath: String?, onImportModel: () -> Unit, onLoadModel: () -> Unit, ramGb: Double,
    useCpuOnly: Boolean, onCpuOnlyChange: (Boolean) -> Unit, engineBackend: String,
    engineLoadTimeMs: Long, firstTokenTimeMs: Long, responseTimeMs: Long, responseWordCount: Int,
    updatesRepo: String, onUpdatesRepo: (String) -> Unit, updateStatus: String, updateBusy: Boolean,
    availableUpdate: UpdateRelease?, onCheckUpdates: () -> Unit, onInstallUpdate: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF101610), Ink, Color(0xFF070A08)))).padding(horizontal = 26.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(when (activeTab) {
                    "CHAT" -> title
                    "VOICE" -> "Voice"
                    "KNOWLEDGE" -> "Knowledge"
                    "MEMORY" -> "Memory"
                    "ACTIONS" -> "Device actions"
                    "PROFILE" -> "Your profile"
                    else -> "Settings"
                }, color = MainText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (activeTab == "CHAT") "YOUR PRIVATE ASSISTANT" else "UBS · PERSONAL WORKSPACE", color = Muted, fontSize = 11.sp, letterSpacing = 0.7.sp)
            }
            if (activeTab == "CHAT") {
                Surface(color = Panel, shape = RoundedCornerShape(9.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                    Text(if (localReady) "READY" else if (busy) "SETTING UP" else "NEEDS SETUP", color = if (localReady) Green else Muted,
                        fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        AnimatedVisibility(
            visible = modelSetupStep in setOf("DOWNLOADING", "LOADING", "IMPORTING", "ERROR", "WAITING_FOR_WIFI")
        ) {
            Box(Modifier.fillMaxWidth().padding(top = 14.dp), contentAlignment = Alignment.Center) {
                ModelSetupProgressCard(
                    step = modelSetupStep,
                    downloadedBytes = modelDownloadBytes,
                    totalBytes = modelDownloadTotalBytes,
                    speedBytesPerSecond = modelDownloadSpeedBytesPerSecond,
                    onRetry = onSetupModel,
                    modifier = Modifier.widthIn(max = 920.dp)
                )
            }
        }
        AnimatedContent(
            targetState = activeTab,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                (fadeIn(tween(240, easing = FastOutSlowInEasing)) + slideInVertically(initialOffsetY = { it / 24 })) togetherWith
                    (fadeOut(tween(160)) + slideOutVertically(targetOffsetY = { -it / 28 }))
            },
            label = "ubs-workspace-tab-transition"
        ) { tab ->
            when (tab) {
                "CHAT" -> ChatScreen(
                chat = chat, input = input, onInputChange = onInputChange, onSend = onSend,
                busy = busy, streaming = streaming, firstTokenReceived = firstTokenReceived,
                onStop = onStop, localReady = localReady, onSetupModel = onSetupModel,
                deepThink = deepThink, onDeepThinkChange = onDeepThinkChange
            )
            "VOICE" -> VoiceScreen(voiceStatus)
            "KNOWLEDGE" -> KnowledgeScreen(knowledge, status, onImportKnowledge, onDeleteKnowledge)
            "MEMORY" -> MemoryScreen(memoryDraft, onMemoryDraft, onSaveMemory, onClearMemory)
            "ACTIONS" -> ActionsScreen(LocalContext.current)
            "PROFILE" -> ProfileScreen()
            else -> SettingsScreen(
                status = status, modelPath = modelPath, onImportModel = onImportModel, onLoadModel = onLoadModel,
                webContextEnabled = webContextEnabled, onWebContextChange = onWebContextChange,
                ramGb = ramGb, updatesRepo = updatesRepo, onUpdatesRepo = onUpdatesRepo,
                updateStatus = updateStatus, updateBusy = updateBusy, availableUpdate = availableUpdate,
                onCheckUpdates = onCheckUpdates, onInstallUpdate = onInstallUpdate,
                useCpuOnly = useCpuOnly, onCpuOnlyChange = onCpuOnlyChange, engineBackend = engineBackend,
                engineLoadTimeMs = engineLoadTimeMs, firstTokenTimeMs = firstTokenTimeMs,
                responseTimeMs = responseTimeMs, responseWordCount = responseWordCount
            )
            }
        }
    }
}

@Composable
private fun ChatScreen(
    chat: List<ChatLine>, input: String, onInputChange: (String) -> Unit, onSend: () -> Unit,
    busy: Boolean, streaming: Boolean, firstTokenReceived: Boolean, onStop: () -> Unit,
    localReady: Boolean, onSetupModel: () -> Unit,
    deepThink: Boolean, onDeepThinkChange: (Boolean) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(chat.size, chat.lastOrNull()?.text) {
        if (chat.isNotEmpty()) listState.animateScrollToItem(chat.lastIndex)
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        LazyColumn(
            state = listState, modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 22.dp, bottom = 20.dp)
        ) {
            if (chat.isEmpty()) item {
                Column(
                    Modifier.widthIn(max = 860.dp).fillMaxWidth().padding(top = 42.dp, start = 12.dp, end = 12.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1E281F), Color(0xFF141B15), Color(0xFF0D120E))))
                        .padding(horizontal = 28.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(Modifier.size(54.dp).background(PanelRaised, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                        Text("U", color = Accent, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    }
                    Text("What’s on your mind?", color = MainText, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                    Text("A private AI workspace powered by a 4-billion-parameter local model. Your conversations and saved notes stay on this tablet.",
                        color = Muted, fontSize = 14.sp, lineHeight = 19.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    if (!localReady && !busy) {
                        Button(
                            onClick = onSetupModel,
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)
                        ) {
                            Text("Set up Qwen3-4B · ${ModelBootstrap.APPROX_SIZE}", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionCard("Explain a topic", "Break it down clearly") { onInputChange("Explain a topic step by step: ") }
                        SuggestionCard("Use my notes", "Work with local files") { onInputChange("Use my imported notes to help with: ") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionCard("Help me build", "Plan and write code") { onInputChange("Help me build this project: ") }
                        SuggestionCard("Study with me", "Learn actively") { onInputChange("Help me study this topic: ") }
                    }
                }
            }
            items(chat, key = { it.id }) { line -> ChatMessage(line) }
            if (streaming || (busy && !localReady)) item {
                Row(Modifier.fillMaxWidth().padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(Accent, CircleShape))
                    Spacer(Modifier.width(9.dp))
                    Text(
                        when {
                            busy && !localReady -> "Preparing the local model…"
                            !firstTokenReceived -> "Thinking…"
                            else -> "Writing…"
                        },
                        color = Muted, fontSize = 13.sp
                    )
                }
            }
        }
        Column(Modifier.widthIn(max = 850.dp).fillMaxWidth().padding(bottom = 6.dp)) {
            Surface(color = Panel, shape = RoundedCornerShape(19.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Line),
                modifier = Modifier.fillMaxWidth().animateContentSize()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = input, onValueChange = onInputChange, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Message UBS…", color = Muted, fontSize = 14.sp) },
                        minLines = 1, maxLines = 5, enabled = !busy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSend() }),
                        colors = textFieldColors(), shape = RoundedCornerShape(13.dp)
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = deepThink, onCheckedChange = onDeepThinkChange, enabled = !busy)
                            Text("Deep think", color = Muted, fontSize = 12.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        if (streaming) {
                            OutlinedButton(onClick = onStop, shape = RoundedCornerShape(12.dp)) {
                                Text("STOP", color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Button(
                                onClick = onSend,
                                enabled = !busy && input.isNotBlank() && localReady,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)
                            ) {
                                Text("↑", fontSize = 19.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
            Text(if (localReady) "Answers are generated on this device. Public reference lookup can add current context." else "Connect to Wi-Fi and use Set up UBS model above.",
                color = Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
        }
    }
}

@Composable
private fun SuggestionCard(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        color = PanelRaised,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF354437)),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.width(176.dp).clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ChatMessage(line: ChatLine) {
    val isUser = line.role == "user"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        if (!isUser) {
            Box(Modifier.size(27.dp).background(PanelRaised, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                Text("U", color = Accent, fontSize = 15.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(10.dp))
        }
        Surface(
            color = if (isUser) Accent else Panel,
            shape = RoundedCornerShape(if (isUser) 18.dp else 15.dp),
            border = if (isUser) null else androidx.compose.foundation.BorderStroke(1.dp, Line),
            modifier = Modifier.widthIn(max = 740.dp).fillMaxWidth(if (isUser) 0.82f else 0.91f)
        ) {
            Text(line.text.ifBlank { " " }, color = if (isUser) Ink else MainText, fontSize = 15.sp, lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = if (isUser) 14.dp else 0.dp, vertical = if (isUser) 11.dp else 1.dp))
        }
    }
}

@Composable
private fun VoiceScreen(status: String) {
    Column(Modifier.fillMaxSize().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        InfoCard(
            "NATIVE VOICE MODEL NOT INCLUDED",
            "This build does not include a local audio-to-audio model yet. It will not pretend that ordinary text-to-speech is a realistic live voice model. UBS text chat remains available with an imported on-device language model."
        )
        Text("VOICE ENGINE STATUS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Text(status, color = MainText, fontSize = 14.sp)
    }
}

@Composable
private fun KnowledgeScreen(files: List<KnowledgeFile>, status: String, onImport: () -> Unit, onDelete: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        InfoCard("PRIVATE KNOWLEDGE VAULT", "Import .txt, .md or .json notes. The local model can retrieve relevant passages from these files. Imported files stay in app-private storage and are not uploaded.")
        Button(onClick = onImport, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
            Text("＋  IMPORT A TEXT FILE", fontWeight = FontWeight.Bold)
        }
        Text("${files.size} FILE(S) INDEXED", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        if (files.isEmpty()) Text("Your vault is empty. Add study notes, reference documents or project files.", color = Muted, fontSize = 14.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(files, key = { it.id }) { file ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(13.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(file.name, color = MainText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("${file.text.length} characters · stored locally", color = Muted, fontSize = 11.sp)
                        }
                        TextButton(onClick = { onDelete(file.id) }) { Text("REMOVE", color = Warning, fontSize = 11.sp) }
                    }
                }
            }
        }
        Text("Knowledge retrieval is not fine-tuning. It lets UBS refer to your source files without changing model weights.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun MemoryScreen(draft: String, onDraftChange: (String) -> Unit, onSave: () -> Unit, onClear: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard("PERSONAL MEMORY", "Save preferences, project context and facts you want UBS to consider across chats. Memory is stored locally on this tablet.")
        OutlinedTextField(value = draft, onValueChange = onDraftChange, modifier = Modifier.fillMaxWidth().height(270.dp),
            placeholder = { Text("Example: I prefer clear explanations with practical examples…", color = Muted) },
            colors = textFieldColors(), maxLines = 14)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
                Text("SAVE MEMORY", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onClear) { Text("CLEAR", color = Warning) }
        }
    }
}


@Composable
private fun ProfileScreen() {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf(LocalData.loadProfileName(context)) }
    var saved by rememberSaveable { mutableStateOf(false) }
    var photoRefresh by remember { mutableStateOf(0) }
    var photoMessage by rememberSaveable { mutableStateOf("") }
    val photo = remember(photoRefresh) { loadProfilePhoto(context) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            runCatching { copyProfilePhoto(context, uri) }
                .onSuccess {
                    photoRefresh += 1
                    photoMessage = "Your photo is saved privately on this tablet."
                }
                .onFailure { photoMessage = it.message ?: "Could not save this photo." }
        }
    }

    Column(
        Modifier.fillMaxSize()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = 820.dp)
            .padding(top = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Your profile", color = MainText, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        Text("Your name and photo are stored on this device. Nothing is uploaded.", color = Muted, fontSize = 15.sp, lineHeight = 19.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(PanelRaised)
                    .clickable { photoPicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (photo != null) {
                    Image(
                        bitmap = photo,
                        contentDescription = "Your profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(name.trim().take(1).uppercase().ifBlank { "U" }, color = MainText, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name.ifBlank { "Personal profile" }, color = MainText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Personal account", color = Muted, fontSize = 13.sp)
                TextButton(onClick = { photoPicker.launch("image/*") }) {
                    Text(if (photo == null) "ADD PHOTO" else "CHANGE PHOTO", color = MainText, fontSize = 12.sp)
                }
            }
        }
        if (photoMessage.isNotBlank()) Text(photoMessage, color = Muted, fontSize = 13.sp)
        SettingsCard("DISPLAY NAME") {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(32); saved = false },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Your name", color = Muted) },
                colors = textFieldColors()
            )
            Button(
                onClick = {
                    val clean = name.trim().ifBlank { "Personal profile" }
                    name = clean
                    LocalData.saveProfileName(context, clean)
                    saved = true
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)
            ) {
                Text(if (saved) "SAVED" else "SAVE PROFILE", fontWeight = FontWeight.SemiBold)
            }
            if (saved) Text("Your profile was saved on this device.", color = Green, fontSize = 13.sp)
        }
    }
}

private fun copyProfilePhoto(context: Context, uri: Uri) {
    val destination = File(context.filesDir, "ubs-profile-photo")
    val temporary = File(context.filesDir, "ubs-profile-photo.tmp")
    val input = context.contentResolver.openInputStream(uri)
        ?: error("Android could not open the selected photo.")
    try {
        var total = 0L
        input.use { source ->
            temporary.outputStream().buffered().use { target ->
                val buffer = ByteArray(32 * 1024)
                while (true) {
                    val count = source.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= 12L * 1024L * 1024L) { "Choose a profile photo smaller than 12 MB." }
                    target.write(buffer, 0, count)
                }
            }
        }
        require(total > 0L) { "The selected photo is empty." }
        if (destination.exists()) check(destination.delete()) { "Could not replace the old profile photo." }
        check(temporary.renameTo(destination)) { "Could not save the profile photo." }
    } catch (error: Exception) {
        temporary.delete()
        throw error
    }
}

private fun loadProfilePhoto(context: Context): ImageBitmap? {
    val file = File(context.filesDir, "ubs-profile-photo")
    if (!file.exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > 512 || bounds.outHeight / sample > 512) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(file.absolutePath, options)?.asImageBitmap()
}

@Composable
private fun SettingsScreen(
    status: String, modelPath: String?, onImportModel: () -> Unit, onLoadModel: () -> Unit,
    webContextEnabled: Boolean, onWebContextChange: (Boolean) -> Unit, ramGb: Double,
    updatesRepo: String, onUpdatesRepo: (String) -> Unit, updateStatus: String, updateBusy: Boolean,
    availableUpdate: UpdateRelease?, onCheckUpdates: () -> Unit, onInstallUpdate: () -> Unit,
    useCpuOnly: Boolean, onCpuOnlyChange: (Boolean) -> Unit, engineBackend: String,
    engineLoadTimeMs: Long, firstTokenTimeMs: Long, responseTimeMs: Long, responseWordCount: Int
) {
    Column(
        Modifier.fillMaxSize()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = 1_080.dp)
            .padding(top = 18.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        InfoCard("DEVICE PROFILE", "Detected memory: ${"%.1f".format(ramGb)} GB RAM. Storage is separate. Model performance depends on free memory, temperature and model quantisation; no speed claim is made until the tablet is tested.")
        SettingsCard("ON-DEVICE LANGUAGE MODEL") {
            Text(modelPath?.substringAfterLast('/') ?: "No model imported", color = MainText, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedButton(onClick = onImportModel, modifier = Modifier.weight(1f)) {
                    Text("IMPORT MODEL", color = MainText, fontSize = 11.sp)
                }
                Button(onClick = onLoadModel, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
                    Text("LOAD MODEL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text("Import a compatible .litertlm model file. A compact quantised model is the practical starting point for this tablet. UBS does not train a large language model from scratch on-device.", color = Muted, fontSize = 12.sp, lineHeight = 15.sp)
        }
        SettingsCard("MODEL CAPABILITY") {
            Text("Qwen3-4B · 4 billion parameters · mixed INT4 quantisation", color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("The model download is about 2.12 GiB and supports a 4,096-token model context. UBS caps the working context at 3,072 tokens to reduce memory pressure on this 8 GB tablet.", color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
            Text("A larger model can improve answer quality, but it is not automatically faster. Normal mode keeps extra reasoning off; Deep Think is available when needed. Actual speed and stability depend on free RAM, GPU support and temperature.", color = Warning, fontSize = 12.sp, lineHeight = 16.sp)
        }
        SettingsCard("ENGINE BACKEND") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Use CPU only", color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Enable this if the GPU backend crashes or fails to load.", color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
                }
                Switch(checked = useCpuOnly, onCheckedChange = onCpuOnlyChange)
            }
            Text("Active backend: $engineBackend", color = MainText, fontSize = 13.sp)
        }
        SettingsCard("ENGINE DIAGNOSTICS") {
            Text("Model load: ${formatMillis(engineLoadTimeMs)}", color = MainText, fontSize = 12.sp)
            Text("Time to first token: ${formatMillis(firstTokenTimeMs)}", color = MainText, fontSize = 12.sp)
            Text("Last reply: ${formatMillis(responseTimeMs)} · $responseWordCount words", color = MainText, fontSize = 12.sp)
            Text("Send a prompt requesting about 200 words to capture a useful speed sample.", color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
        }
        SettingsCard("LOCAL AI & PRIVACY") {
            Text("UBS runs the selected LiteRT-LM model on this tablet. Chat history, saved memory and imported documents stay in app storage. When Public Web Context is enabled, only the current topic query is sent to Wikipedia; the full conversation and private files are not uploaded. No cloud AI model is configured in this build.", color = MainText, fontSize = 12.sp, lineHeight = 15.sp)
        }
        SettingsCard("PUBLIC WEB CONTEXT") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Retrieve reference extracts", color = MainText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("When enabled, UBS sends the current prompt text as a search query to Wikipedia and adds short public extracts to the local model prompt. Your chat history and private documents are not sent.", color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
                }
                Switch(checked = webContextEnabled, onCheckedChange = onWebContextChange)
            }
            Text("This is limited public reference retrieval, not a general web search engine and not a large online AI model. It may not find breaking news or cover every topic. Turn it off to keep chat requests off the network.", color = Warning, fontSize = 11.sp, lineHeight = 14.sp)
        }
        SettingsCard("APP UPDATES") {
            Text("The in-app updater checks published GitHub Releases for a signed APK and SHA-256 file. Debug builds appear under Actions and cannot be installed as safe in-place updates. Android preserves local data only when the package ID and permanent signing certificate match.", color = Muted, fontSize = 14.sp, lineHeight = 17.sp)
            OutlinedTextField(value = updatesRepo, onValueChange = onUpdatesRepo, modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("GitHub repository: owner/repository") }, colors = textFieldColors())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCheckUpdates, enabled = !updateBusy && updatesRepo.isNotBlank(), modifier = Modifier.weight(1f)) {
                    Text(if (updateBusy) "CHECKING…" else "CHECK UPDATES", color = MainText, fontSize = 11.sp)
                }
                if (availableUpdate != null) Button(onClick = onInstallUpdate, enabled = !updateBusy, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) {
                    Text("UPDATE NOW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                updateStatus,
                color = when {
                    availableUpdate != null -> Green
                    updateStatus.startsWith("No signed Release") -> Warning
                    updateStatus.startsWith("GitHub") -> Warning
                    else -> Muted
                },
                fontSize = 14.sp,
                lineHeight = 17.sp
            )
            availableUpdate?.let { Text("${it.title}\n${it.notes}", color = MainText, fontSize = 12.sp, lineHeight = 14.sp) }
            Text("Android will ask you to confirm an update installation. UBS verifies the downloaded file's SHA-256 before opening the installer.", color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
        }
        SettingsCard("VOICE") {
            Text("Native speech-to-speech is not included yet. This build does not replace it with basic Android text-to-speech.", color = MainText, fontSize = 12.sp, lineHeight = 15.sp)
        }
        Text("APP STATUS · $status", color = Muted, fontSize = 11.sp, lineHeight = 14.sp, modifier = Modifier.padding(bottom = 18.dp))
    }
}

private fun formatMillis(value: Long): String =
    if (value < 0L) "Not measured" else "${"%.2f".format(value / 1000.0)}s"


@Composable
private fun ModelSetupProgressCard(
    step: String,
    downloadedBytes: Long,
    totalBytes: Long,
    speedBytesPerSecond: Long,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val downloading = step == "DOWNLOADING"
    val fraction = if (totalBytes > 0L) {
        (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val title = when (step) {
        "DOWNLOADING" -> "Downloading Qwen3-4B · 4B parameters"
        "LOADING" -> "Loading the model into memory"
        "IMPORTING" -> "Importing your local model"
        "WAITING_FOR_WIFI" -> "Wi-Fi connection required"
        "ERROR" -> "Model setup needs attention"
        else -> "Setting up your local model"
    }
    val description = when (step) {
        "DOWNLOADING" -> "One-time download · saved to private storage · chat stays on this device"
        "LOADING" -> "Download complete. UBS is preparing the model runtime and loading model weights."
        "IMPORTING" -> "Copying the selected model into UBS private storage."
        "WAITING_FOR_WIFI" -> "Connect to Wi-Fi, then retry the ${ModelBootstrap.APPROX_SIZE} Qwen3-4B download."
        "ERROR" -> "The model could not be prepared. Read the app status below, then retry."
        else -> "Preparing the on-device language model."
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF354437)),
        elevation = CardDefaults.cardElevation(defaultElevation = 9.dp)
    ) {
        Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF202A21), Panel, Color(0xFF101610))))) {
            Column(
                Modifier.fillMaxWidth().padding(19.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                            .background(Accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("AI", color = Accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, color = MainText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(description, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    if (downloading && totalBytes > 0L) {
                        Text(
                            "${(fraction * 100f).toInt()}%",
                            color = Accent,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (downloading) {
                    if (totalBytes > 0L) {
                        LinearProgressIndicator(
                            progress = fraction,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = Accent,
                            trackColor = Color(0xFF2B382D)
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = Accent,
                            trackColor = Color(0xFF2B382D)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (totalBytes > 0L) "${formatBytes(downloadedBytes)} of ${formatBytes(totalBytes)}"
                            else "${formatBytes(downloadedBytes)} downloaded",
                            color = MainText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.weight(1f))
                        Text("Approx. ${ModelBootstrap.APPROX_SIZE}", color = Muted, fontSize = 11.sp)
                    }
                    val speedLabel = if (speedBytesPerSecond > 0L) {
                        val remaining = if (totalBytes > downloadedBytes) totalBytes - downloadedBytes else 0L
                        "${formatBytes(speedBytesPerSecond)}/s · ${formatDuration(remaining / speedBytesPerSecond)} left"
                    } else {
                        "Measuring download speed…"
                    }
                    Text(speedLabel, color = Muted, fontSize = 11.sp)
                } else if (step == "LOADING" || step == "IMPORTING") {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = Accent,
                        trackColor = Color(0xFF2B382D)
                    )
                    Text(
                        "This step can take a while on a tablet. Keep UBS open while the runtime loads.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                } else if (step == "ERROR" || step == "WAITING_FOR_WIFI") {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text(if (step == "ERROR") "RETRY SETUP" else "RETRY DOWNLOAD", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun formatBytes(value: Long): String {
    if (value < 0L) return "0 MB"
    val mb = value / (1024.0 * 1024.0)
    return if (mb >= 1024.0) "${"%.2f".format(mb / 1024.0)} GB" else "${mb.toInt()} MB"
}

private fun formatDuration(seconds: Long): String {
    if (seconds <= 0L) return "under a minute"
    val minutes = seconds / 60L
    val remainder = seconds % 60L
    return if (minutes > 0L) "${minutes}m ${remainder}s" else "${remainder}s"
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.25.sp)
            content()
        }
    }
}

@Composable
private fun ActionsScreen(context: Context) {
    val apps = remember { queryLaunchableApps(context) }
    Column(Modifier.fillMaxSize().padding(top = 15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoCard("DEVICE SHORTCUTS", "These actions require your tap. UBS does not silently install or uninstall apps, grant permissions, or control the tablet without an explicit action.")
        OutlinedButton(onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }, modifier = Modifier.fillMaxWidth()) {
            Text("OPEN ANDROID SETTINGS", color = MainText)
        }
        OutlinedButton(onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }, modifier = Modifier.fillMaxWidth()) {
            Text("OPEN WI-FI SETTINGS", color = MainText)
        }
        Text("LAUNCH AN INSTALLED APP", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(apps, key = { it.packageName }) { app ->
                Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable {
                    val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                    if (launch != null) runCatching { context.startActivity(launch) }
                }) { Text(app.label, color = MainText, fontSize = 14.sp, modifier = Modifier.padding(13.dp)) }
            }
        }
    }
}

private data class LaunchableApp(val label: String, val packageName: String)

@Suppress("DEPRECATION")
private fun queryLaunchableApps(context: Context): List<LaunchableApp> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val activities = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
    return activities.mapNotNull { info ->
        val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
        LaunchableApp(info.loadLabel(context.packageManager).toString(), packageName)
    }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PanelRaised),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.25.sp)
            Text(body, color = MainText, fontSize = 13.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun textFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = MainText,
    unfocusedTextColor = MainText,
    focusedBorderColor = Accent,
    unfocusedBorderColor = Line,
    focusedLabelColor = Accent,
    unfocusedLabelColor = Muted,
    cursorColor = Accent
)

private fun replaceChatLine(chat: MutableList<ChatLine>, id: String, text: String) {
    val index = chat.indexOfFirst { it.id == id }
    if (index >= 0) chat[index] = chat[index].copy(text = text)
}

private fun copyModel(context: Context, uri: Uri): File {
    val destination = ModelBootstrap.modelFile(context)
    val temp = File(context.noBackupFilesDir, "ubs-qwen3-4b.litertlm.tmp")
    val backup = File(context.noBackupFilesDir, "ubs-qwen3-4b.litertlm.bak")
    val maxModelBytes = 2_500_000_000L
    val reserveBytes = 300_000_000L
    val availableBytes = StatFs(context.noBackupFilesDir.absolutePath).availableBytes
    require(availableBytes > reserveBytes + 10_000_000L) {
        "There is not enough free storage to safely import a model."
    }
    val input = context.contentResolver.openInputStream(uri) ?: error("Android could not open the selected model file.")
    try {
        input.use { source ->
            temp.outputStream().buffered().use { target ->
                val buffer = ByteArray(1024 * 1024)
                var total = 0L
                while (true) {
                    val count = source.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= maxModelBytes) { "This model file exceeds UBS's 2.5 GB import limit. Use a smaller quantised model." }
                    require(total + reserveBytes <= availableBytes) { "Not enough free storage remains to safely finish this import." }
                    target.write(buffer, 0, count)
                }
            }
        }
        require(temp.length() > 10_000_000L) { "The selected file is too small to be a model." }
        if (backup.exists()) backup.delete()
        if (destination.exists()) check(destination.renameTo(backup)) { "Could not preserve the previous model file." }
        if (!temp.renameTo(destination)) {
            if (backup.exists()) backup.renameTo(destination)
            error("Could not move the imported model into private storage.")
        }
        backup.delete()
        return destination
    } catch (error: Exception) {
        temp.delete()
        if (!destination.exists() && backup.exists()) backup.renameTo(destination)
        throw error
    }
}

private fun findModel(context: Context): File? = ModelBootstrap.modelFile(context)
    .takeIf { it.exists() && it.length() > 1_500_000_000L }

private fun removeLegacyModel(context: Context) {
    runCatching { File(context.noBackupFilesDir, "ubs-local-model.litertlm").delete() }
}

private fun totalRamGb(context: Context): Double {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val info = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(info)
    return info.totalMem / (1024.0 * 1024.0 * 1024.0)
}

