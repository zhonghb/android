package sh.kettu.android.ui.bots
import sh.kettu.android.system.BackgroundWords
import sh.kettu.android.ui.common.topSafeInsetPadding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import sh.kettu.android.app.AppModel
import sh.kettu.android.app.AppRoute
import sh.kettu.android.app.HostModel
import sh.kettu.android.app.HostUiState
import sh.kettu.android.app.KettuStrings
import sh.kettu.android.app.SessionRef
import sh.kettu.android.app.buildBotChatStart
import sh.kettu.android.app.modelOrigin
import sh.kettu.android.app.resolveBotActiveModelLabel
import sh.kettu.android.app.resolveBotComposerOptions
import sh.kettu.android.app.resolveBotModeOption
import sh.kettu.android.theme.KettuIcon
import sh.kettu.android.theme.KettuIconView
import sh.kettu.android.theme.KettuMonoFont
import sh.kettu.android.theme.KettuType
import sh.kettu.android.theme.LocalLanguageVersion
import sh.kettu.android.theme.Palette
import sh.kettu.android.theme.tabular
import sh.kettu.android.ui.common.AlertDialog
import sh.kettu.android.ui.common.DotMatrix
import sh.kettu.android.ui.common.DropdownMenu
import sh.kettu.android.ui.common.HostLinkVisual
import sh.kettu.android.ui.common.KettuButton
import sh.kettu.android.ui.common.KettuButtonStyle
import sh.kettu.android.ui.common.KettuDialogTextField
import sh.kettu.android.ui.common.KettuGlassIconButton
import sh.kettu.android.ui.common.KettuGlassStyle
import sh.kettu.android.ui.common.LazyListKeyUtils
import sh.kettu.android.ui.common.LocalDustCoordinator
import sh.kettu.android.ui.common.LocalKettuHazeState
import sh.kettu.android.ui.common.ModalBottomSheet
import sh.kettu.android.ui.common.ProvideDismissFocusOnTapOutside
import sh.kettu.android.ui.common.StarryGalaxyBackdrop
import sh.kettu.android.ui.common.StarryTokens
import sh.kettu.android.ui.common.SwipeRevealRow
import sh.kettu.android.ui.common.SwipeRowAction
import sh.kettu.android.ui.common.swipeRevealSemantics
import sh.kettu.android.ui.common.DustKey
import sh.kettu.android.ui.common.DustPart
import sh.kettu.android.ui.common.dustAnchor
import sh.kettu.android.ui.common.kettuGlass
import sh.kettu.android.ui.common.kettuHazeSource
import sh.kettu.android.ui.common.kettuPressScale
import sh.kettu.android.ui.common.preserveFocusOnTap
import sh.kettu.android.ui.common.rememberKettuHazeState
import sh.kettu.android.ui.composer.ComposerBottomBackdrop
import sh.kettu.android.ui.composer.ComposerModeIconButton
import sh.kettu.android.ui.composer.ComposerPlusButton
import sh.kettu.android.ui.composer.ComposerSendFace
import sh.kettu.android.ui.composer.KettuGlassComposerTray
import sh.kettu.android.ui.composer.ModelComposerPill
import sh.kettu.android.ui.composer.ModelPickerSheet
import sh.kettu.android.ui.composer.PermissionModeSheet
import sh.kettu.android.ui.composer.SendFace
import sh.kettu.android.ui.session.SessionBackButton
import sh.kettu.kit.client.memoryEntries
import sh.kettu.kit.client.memoryOverview
import sh.kettu.kit.client.queryMemory
import sh.kettu.kit.model.AgentProviderRouting
import sh.kettu.kit.model.BotChat
import sh.kettu.kit.model.BotChatKind
import sh.kettu.kit.model.BotMemoryProposal
import sh.kettu.kit.model.BotPausedCall
import sh.kettu.kit.model.BotPermissionMode
import sh.kettu.kit.model.BotRequestStatus
import sh.kettu.kit.model.BotSpaceList
import sh.kettu.kit.model.BotStatus
import sh.kettu.kit.model.BotTaskSections
import sh.kettu.kit.model.BotView
import sh.kettu.kit.model.ConfigOption
import sh.kettu.kit.model.ConfigValue
import sh.kettu.kit.model.HostAdminEvent
import sh.kettu.kit.model.MemoryEntry
import sh.kettu.kit.model.MemoryLayer
import sh.kettu.kit.model.MemoryOverview
import sh.kettu.kit.model.MemoryScope
import sh.kettu.kit.model.SessionAttention
import sh.kettu.kit.model.SessionProviderArg
import sh.kettu.kit.model.SessionProviderView
import sh.kettu.kit.model.SessionSummary
import sh.kettu.kit.model.UserContent
import sh.kettu.kit.model.activeSpeed
import sh.kettu.kit.model.shownEffortLabel
import java.util.UUID

/**
 * Bot A·V Hub matching Desktop 12-08 A·V and iOS PR #222 (`BotPage.swift`):
 * - Clean top bar: circular Back button, `•••` menu (`New chat`, `Quick dispatch…`, `Work record`, `Pause/Resume`) + Settings gear
 * - Centered `BotAVProfileHeader` (64dp avatar, name + `@handle`, live status + host, ROLE.md first sentence)
 * - Offline & paused banners (with Resume and `BotPausedCallsSheet`)
 * - Segmented `Tasks | Memory | Files` switcher (`BotAVSegmentedBar`) + compact preview (`BotAVSegmentPreview`) with `"All ›"`
 * - Conversations list (`Chats · One shared memory`, search bar, Default chat, Your chats, Channels, collapsible Archived chats)
 * - Floating bottom bar (`New chat with <Bot>` + default model pill, or Paused / Offline bar variants)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotPageScreen(
    app: AppModel,
    host: HostModel,
    botId: String,
    onNavigate: (AppRoute) -> Unit,
    onBack: () -> Unit,
) {
    val _lang = LocalLanguageVersion.current
    val colors = Palette.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val dustCoordinator = LocalDustCoordinator.current

    val hostState by host.state.collectAsState()
    val bot = hostState.bot(botId)
    val isOnline = hostState.effectiveLinkVisual() == HostLinkVisual.Online

    val screenUuid = remember(host.id, botId) { UUID.randomUUID() }
    DisposableEffect(host.id, botId) {
        host.botAppear(screenUuid, botId, null)
        onDispose { host.botDisappear(screenUuid) }
    }

    var spaceList by remember(host.id, botId) { mutableStateOf<BotSpaceList?>(null) }
    var memoryOverview by remember(host.id, botId) { mutableStateOf<MemoryOverview?>(null) }
    var memoryEntries by remember(host.id, botId) { mutableStateOf<List<MemoryEntry>>(emptyList()) }
    var memoryTotalCount by remember(host.id, botId) { mutableStateOf<Int?>(null) }
    var botsRefreshed by remember(host.id, botId) { mutableStateOf(false) }
    var selectedSegment by rememberSaveable(host.id, botId) { mutableStateOf(BotPanelSection.Tasks) }
    var showBotOverviewSheet by remember { mutableStateOf(false) }

    suspend fun loadBotMemoryPreview() {
        val ov = runCatching { host.client.memoryOverview() }.getOrNull()
        if (ov != null) memoryOverview = ov
        val botLayer = (ov ?: memoryOverview)?.layerStatus(MemoryLayer.BOT)
        if (botLayer?.isDegraded == true) {
            memoryEntries = emptyList()
            memoryTotalCount = 0
            return
        }
        val botScope = MemoryScope.Bot(botId)
        val serverMemCount = hostState.bot(botId)?.memoryCount ?: 0
        if (botLayer != null && !botLayer.isBuiltin) {
            val result = runCatching { host.client.queryMemory(botScope, limit = 5) }.getOrNull()
            if (result != null) {
                memoryEntries = result.items
                memoryTotalCount = result.total ?: maxOf(serverMemCount, result.items.size)
            }
        } else {
            val fetched = runCatching { host.client.memoryEntries(botScope) }.getOrNull()
            if (fetched != null) {
                memoryEntries = fetched
                memoryTotalCount = fetched.size
            }
        }
    }

    suspend fun refreshBotOverviewData() {
        if (!isOnline) return
        coroutineScope {
            launch {
                host.refreshBots().onSuccess { botsRefreshed = true }
                host.refreshBot(botId)
            }
            launch { host.refreshBotMemoryProposals(botId) }
            launch { host.botSpaceList(botId).onSuccess { spaceList = it } }
            launch { loadBotMemoryPreview() }
        }
    }

    fun reloadMemories() {
        if (!isOnline) return
        scope.launch {
            host.refreshBotMemoryProposals(botId)
            loadBotMemoryPreview()
            host.refreshBot(botId)
        }
    }

    LaunchedEffect(host.id, botId, isOnline) {
        if (isOnline) {
            refreshBotOverviewData()
        }
    }

    // Re-sync counts whenever the user returns from Tasks / Memory / Space panels or chats.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, host.id, botId, isOnline) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && isOnline) {
                scope.launch { refreshBotOverviewData() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Pull latest space & memory counters when opening the tri-capsule overview sheet.
    LaunchedEffect(showBotOverviewSheet, isOnline) {
        if (showBotOverviewSheet && isOnline) {
            coroutineScope {
                launch { host.botSpaceList(botId).onSuccess { spaceList = it } }
                launch { loadBotMemoryPreview() }
                launch { host.refreshBotMemoryProposals(botId) }
            }
        }
    }

    // Refresh space & memory counts whenever live Bot activity advances in the background.
    LaunchedEffect(host.id, botId, isOnline, bot?.lastActivityAt, bot?.updatedAt, bot?.memoryCount) {
        if (!isOnline || bot == null) return@LaunchedEffect
        coroutineScope {
            launch { host.botSpaceList(botId).onSuccess { spaceList = it } }
            launch { loadBotMemoryPreview() }
        }
    }

    LaunchedEffect(host.id, botId, isOnline) {
        if (!isOnline) return@LaunchedEffect
        host.channel.events.collect { raw ->
            val obj = raw.payload as? JsonObject ?: return@collect
            when (HostAdminEvent.fromJson(obj)) {
                HostAdminEvent.MemoryChanged,
                HostAdminEvent.PluginsChanged,
                -> loadBotMemoryPreview()
                else -> Unit
            }
        }
    }

    var searchQuery by rememberSaveable(host.id, botId) { mutableStateOf("") }
    var archivedExpanded by rememberSaveable(host.id, botId) { mutableStateOf(false) }
    var openedSwipeKey by remember { mutableStateOf<String?>(null) }
    var moreMenuOpen by remember { mutableStateOf(false) }
    var showPausedCalls by remember { mutableStateOf(false) }
    var showQuickDispatch by remember { mutableStateOf(false) }
    var creatingChat by remember { mutableStateOf(false) }
    var launcherDraft by rememberSaveable(host.id, botId) { mutableStateOf("") }
    var launcherSending by remember { mutableStateOf(false) }
    // A text whose send did not get through, and the chat made for it.
    var launcherUnsent by rememberSaveable(host.id, botId) { mutableStateOf<Pair<String, String>?>(null) }
    var launcherAgentOverride by remember(host.id, botId) { mutableStateOf<String?>(null) }
    var launcherPicks by remember(host.id, botId) { mutableStateOf<Map<String, ConfigValue>>(emptyMap()) }
    var launcherProvider by remember(host.id, botId) { mutableStateOf<SessionProviderArg?>(null) }
    var showLauncherModelSheet by remember { mutableStateOf(false) }
    var showLauncherModeSheet by remember { mutableStateOf(false) }
    var composerHeightPx by remember { mutableIntStateOf(0) }
    var renamingChat by remember { mutableStateOf<BotChat?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deletingChat by remember { mutableStateOf<BotChat?>(null) }

    if (bot == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.app)
                .topSafeInsetPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SessionBackButton(otherWaitingCount = 0, onClick = onBack)
                Text(
                    text = KettuStrings.t("Bot"),
                    style = KettuType.navTitle,
                    color = colors.ink,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            BotDetailEmptyStage(
                icon = KettuIcon.Bot,
                title = KettuStrings.t("Bot not found"),
                subtitle = KettuStrings.t("This Bot may have been removed or its computer is offline."),
            )
        }
        return
    }

    val sessionsById = remember(hostState.sessions) { hostState.sessions.associateBy { it.id } }
    val botRequests = remember(hostState.botRequests, botId) {
        hostState.botRequests.filter { it.botId == botId }
    }
    val taskSections = remember(botRequests) { BotTaskSections.build(botRequests) }
    val pendingMemoryProposals = hostState.botMemoryProposals[botId].orEmpty()
    val botMemoryDegraded = memoryOverview?.layerStatus(MemoryLayer.BOT)?.isDegraded == true
    val overviewStats = remember(
        bot,
        botsRefreshed,
        botRequests.isNotEmpty(),
        taskSections,
        memoryEntries.size,
        memoryTotalCount,
        botMemoryDegraded,
        pendingMemoryProposals.size,
        spaceList,
    ) {
        computeBotOverviewStats(
            bot = bot,
            botRequestsLoaded = botsRefreshed || botRequests.isNotEmpty(),
            taskSections = taskSections,
            memoryEntriesCount = memoryEntries.size,
            memoryTotalCount = memoryTotalCount,
            memoryDegraded = botMemoryDegraded,
            pendingMemoryProposalsCount = pendingMemoryProposals.size,
            spaceList = spaceList,
        )
    }
    val waitingTasksCount = overviewStats.waitingTasksCount
    val runningTasksCount = overviewStats.runningTasksCount

    val allChats = remember(bot.chats, bot.defaultChatId, bot.mainSessionId) { bot.allChats }
    val defaultChat = remember(bot.chats, bot.defaultChatId, bot.mainSessionId) { bot.defaultChat }
    val activeChats = remember(allChats) { allChats.filterNot { it.archived } }
    val archivedChats = remember(allChats) { allChats.filter { it.archived } }

    val trimmedQuery = searchQuery.trim()
    fun matchesSearch(chat: BotChat): Boolean {
        if (trimmedQuery.isEmpty()) return true
        val title = chatDisplayTitle(chat, bot, sessionsById)
        val preview = chatPreviewText(chat, sessionsById)
        return title.contains(trimmedQuery, ignoreCase = true) ||
            preview.contains(trimmedQuery, ignoreCase = true) ||
            (chat.channel?.chatTitle?.contains(trimmedQuery, ignoreCase = true) == true)
    }

    val visibleDefault = remember(defaultChat, trimmedQuery, sessionsById) {
        defaultChat?.takeIf { !it.archived && matchesSearch(it) }
    }
    val visibleUserChats = remember(activeChats, defaultChat, trimmedQuery, sessionsById) {
        activeChats
            .filter { it.id != defaultChat?.id && it.kind != BotChatKind.CHANNEL }
            .filter(::matchesSearch)
            .sortedByDescending { it.updatedAt }
    }
    val visibleChannelChats = remember(activeChats, trimmedQuery, sessionsById) {
        activeChats
            .filter { it.kind == BotChatKind.CHANNEL }
            .filter(::matchesSearch)
            .sortedByDescending { it.updatedAt }
    }
    val visibleArchivedChats = remember(archivedChats, trimmedQuery, sessionsById) {
        archivedChats.filter(::matchesSearch).sortedByDescending { it.updatedAt }
    }

    val isSoleEmptyChat = activeChats.size == 1 && activeChats.first().sessionId == null
    fun canDismissChat(chat: BotChat): Boolean = !chat.archived && !(isSoleEmptyChat && chat.id == activeChats.first().id)
    fun canDeleteChat(chat: BotChat): Boolean = !(isSoleEmptyChat && chat.id == activeChats.first().id)

    fun archiveWithUndo(chat: BotChat) {
        scope.launch {
            host.archiveBotChat(bot.id, chat.id)
                .onSuccess {
                    val label = if (chat.kind == BotChatKind.CHANNEL) {
                        KettuStrings.t("Chat closed")
                    } else {
                        KettuStrings.t("Chat archived")
                    }
                    app.showAsyncToast(
                        message = label,
                        actionLabel = KettuStrings.t("Undo"),
                        onAction = {
                            host.restoreBotChat(bot.id, chat.id)
                                .onFailure { err ->
                                    app.showToast(
                                        err.message?.takeIf { it.isNotBlank() } ?: KettuStrings.t("Undo failed"),
                                    )
                                }
                        },
                    )
                }
                .onFailure { app.showToast(it.message ?: KettuStrings.t("Action failed")) }
        }
    }

    fun startNewChat() {
        if (!isOnline || creatingChat) return
        creatingChat = true
        scope.launch {
            host.newBotChat(bot.id)
                .onSuccess { res ->
                    creatingChat = false
                    onNavigate(AppRoute.BotChat(host.id, bot.id, res.chatId))
                }
                .onFailure { err ->
                    creatingChat = false
                    app.showToast(err.message ?: KettuStrings.t("Failed to start chat"))
                }
        }
    }

    val composerAgentId = launcherAgentOverride?.takeIf { it.isNotBlank() } ?: bot.agentId
    val composerAgentDisplayName = remember(composerAgentId, hostState.agents) {
        hostState.agents.firstOrNull { it.id == composerAgentId }?.name ?: composerAgentId
    }
    val composerModelOptions = remember(bot, hostState.agentOptions, launcherPicks, launcherAgentOverride) {
        resolveBotComposerOptions(
            bot = bot,
            sessionOptions = emptyList(),
            agentOptions = hostState.agentOptions,
            preSessionPicks = launcherPicks,
            preSessionAgentId = launcherAgentOverride,
        )
    }
    val composerModeOption = remember(bot, defaultChat, hostState.agentOptions, launcherPicks, launcherAgentOverride) {
        resolveBotModeOption(
            bot = bot,
            chat = defaultChat,
            sessionOptions = emptyList(),
            agentOptions = hostState.agentOptions,
            preSessionPicks = launcherPicks,
            preSessionAgentId = launcherAgentOverride,
        )
    }
    val composerOfficialDisabled = hostState.isOfficialDisabled(composerAgentId)
    val activeLauncherProvider = remember(
        launcherProvider,
        composerAgentId,
        composerOfficialDisabled,
        bot.agentId,
        bot.model,
        hostState.providers,
        hostState.agentProviders,
    ) {
        val effectivePreProv = launcherProvider?.takeUnless {
            it is SessionProviderArg.Official && composerOfficialDisabled
        }
        when {
            effectivePreProv != null -> effectivePreProv.viewOrNull
            composerAgentId == bot.agentId -> {
                val decoded = bot.model?.let(AgentProviderRouting::decodeProviderModelChoice)
                if (decoded != null) {
                    val (provId, modelId) = decoded
                    val record = hostState.providers.firstOrNull { it.id == provId }
                    SessionProviderView(
                        providerId = provId,
                        model = modelId,
                        protocol = AgentProviderRouting.resolveProtocol(composerAgentId, null, record),
                    )
                } else if (!bot.model.isNullOrBlank() && !composerOfficialDisabled) {
                    null
                } else {
                    hostState.defaultProviderView(composerAgentId)
                }
            }
            else -> hostState.defaultProviderView(composerAgentId)
        }
    }
    val activeLauncherProviderRecord = remember(activeLauncherProvider, hostState.providers) {
        activeLauncherProvider?.let { ap -> hostState.providers.firstOrNull { it.id == ap.providerId } }
    }
    val activeLauncherProviderModelName = remember(activeLauncherProvider, activeLauncherProviderRecord) {
        activeLauncherProvider?.let { ap ->
            AgentProviderRouting.displayModelName(
                ap.model,
                activeLauncherProviderRecord?.models?.firstOrNull { it.id == ap.model }?.name,
            )
        }
    }
    val hideOfficialLauncherModelLabel = composerOfficialDisabled && activeLauncherProvider == null
    val activeLauncherModelOrigin = remember(
        hostState,
        composerAgentId,
        activeLauncherProvider,
        composerModelOptions,
    ) {
        hostState.modelOrigin(composerAgentId, activeLauncherProvider, composerModelOptions)
    }.takeUnless { hideOfficialLauncherModelLabel }
    val defaultModelLabel = remember(
        bot,
        composerModelOptions,
        composerAgentDisplayName,
        composerAgentId,
        activeLauncherProviderModelName,
        hideOfficialLauncherModelLabel,
    ) {
        activeLauncherProviderModelName
            ?: if (hideOfficialLauncherModelLabel) {
                KettuStrings.t("No sources")
            } else {
                resolveBotActiveModelLabel(
                    bot = bot,
                    options = composerModelOptions,
                    agentDisplayName = composerAgentDisplayName,
                    effectiveAgentId = composerAgentId,
                )
            }
    }
    val activeEffortLabel = remember(composerModelOptions, hideOfficialLauncherModelLabel) {
        if (hideOfficialLauncherModelLabel) {
            null
        } else {
            composerModelOptions
                .firstOrNull { it.category == ConfigOption.Category.THOUGHT_LEVEL && !it.isBoolean }
                ?.let { shownEffortLabel(it) }
        }
    }
    val activeSpeedVal = remember(composerModelOptions, activeLauncherProvider, hideOfficialLauncherModelLabel) {
        if (activeLauncherProvider != null || hideOfficialLauncherModelLabel) null else composerModelOptions.activeSpeed()
    }
    val totalTasksCount = overviewStats.totalTasksCount
    val totalFilesCount = overviewStats.filesCount
    val density = LocalDensity.current
    val listBottomPadding = with(density) { composerHeightPx.toDp() } + 18.dp

    fun sendFromFocusedLauncher() {
        val text = launcherDraft.trim()
        if (text.isEmpty() || !isOnline || launcherSending) return
        launcherSending = true
        scope.launch {
            val plan = buildBotChatStart(
                bot = bot,
                effectiveAgentId = composerAgentId,
                preSessionPicks = launcherPicks,
                agentOptions = hostState.agentOptions,
                preSessionProvider = launcherProvider,
            )
            runCatching {
                // The same message sent again goes to the chat it was first sent to.
                val chatId = launcherUnsent?.takeIf { it.first == text }?.second
                    ?: host.newBotChat(bot.id).getOrThrow().chatId
                launcherUnsent = text to chatId
                host.sendOnce.send(
                    place = "botPage",
                    to = bot.id,
                    sent = listOf(chatId, text, plan.start.toString()),
                    arrived = { if (launcherDraft.trim() == text) launcherDraft = "" },
                ) { requestId ->
                    host.sendBotChat(
                        botId = bot.id,
                        chatId = chatId,
                        text = text,
                        content = listOf(UserContent.Text(text)),
                        start = plan.start,
                        requestId = requestId,
                    ).getOrThrow()
                }
                chatId
            }.onSuccess { chatId ->
                launcherUnsent = null
                launcherDraft = ""
                launcherSending = false
                onNavigate(AppRoute.BotChat(host.id, bot.id, chatId))
            }.onFailure { err ->
                if (err is CancellationException) throw err
                launcherSending = false
                app.showToast(host.sendFailureWords(err) ?: KettuStrings.t("Failed to start chat"))
            }
        }
    }

    val hazeState = rememberKettuHazeState()

    CompositionLocalProvider(LocalKettuHazeState provides hazeState) {
        ProvideDismissFocusOnTapOutside { dismissFocusModifier ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(dismissFocusModifier)
                .background(colors.app),
        ) {
            // Full-bleed starry Milky Way galaxy backdrop serving as live Haze blur source.
            StarryGalaxyBackdrop(
                modifier = Modifier
                    .fillMaxSize()
                    .kettuHazeSource(hazeState, zIndex = -1f),
            )
            Column(modifier = Modifier.fillMaxSize()) {
                // Option 2 Focused Top Bar: Back | Centered Host Status Pill | Overflow `···`
                BotPageTopBar(
                    bot = bot,
                    hostName = hostState.name,
                    isOnline = isOnline,
                    hasMemoryProposals = pendingMemoryProposals.isNotEmpty(),
                    moreMenuOpen = moreMenuOpen,
                    onMoreMenuChange = { moreMenuOpen = it },
                    onBack = onBack,
                    onOpenSettings = { onNavigate(AppRoute.BotSettings(host.id, bot.id, BotSettingsTab.Brain)) },
                    onNewChat = ::startNewChat,
                    onQuickDispatch = { showQuickDispatch = true },
                    onOpenWorkRecord = { onNavigate(AppRoute.BotWorkRecord(host.id, bot.id)) },
                    onTogglePause = { host.setBotPaused(bot.id, !bot.paused) },
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .imePadding()
                            .kettuHazeSource(hazeState, zIndex = 0f),
                        contentPadding = PaddingValues(top = 12.dp, bottom = listBottomPadding),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                    // Centered Bot Focused Hero (Avatar + Name + 1-line summary)
                    item(key = "bot_focused_hero") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BotAvatarView(
                                avatar = bot.avatar,
                                name = bot.name,
                                size = 60.dp,
                                botId = bot.id,
                                host = host,
                                status = bot.effectiveStatus,
                                showStatusDot = true,
                                isPrivate = bot.isPrivate,
                                offline = !isOnline,
                            )
                            Text(
                                text = bot.name,
                                style = KettuType.proseGreeting.copy(
                                    fontSize = 24.sp,
                                    lineHeight = 30.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.ink,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val roleSummary = bot.description.trim().ifBlank {
                                bot.roleMarkdown.lineSequence()
                                    .map { it.trim().trimStart('#', '-', '*', ' ') }
                                    .firstOrNull { it.isNotBlank() }
                                    .orEmpty()
                            }
                            if (roleSummary.isNotBlank()) {
                                Text(
                                    text = roleSummary,
                                    style = KettuType.facts.copy(fontSize = 13.5.sp),
                                    color = colors.ink2,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Quiet on-demand micro-pill: [ ● 任务 N | 记忆 N | 文件 N ] (NO persistent running banner!)
                    item(key = "bot_quiet_micro_pill") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                modifier = Modifier
                                    .kettuGlass(
                                        shape = CircleShape,
                                        style = KettuGlassStyle.Surface,
                                        tint = if (colors.isDark) StarryTokens.DarkGlassPillTint.copy(alpha = 0.56f) else colors.card,
                                        borderColor = if (colors.isDark) Color.Unspecified else colors.line,
                                        borderWidth = 0.75.dp,
                                        shadowElevation = if (colors.isDark) 6.dp else 2.dp,
                                    )
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val taskDotColor = when {
                                    waitingTasksCount > 0 -> colors.attDot
                                    runningTasksCount > 0 -> colors.online
                                    else -> null
                                }
                                BotQuietMicroPillSegment(
                                    label = if (KettuStrings.isChinese()) "任务" else KettuStrings.t("Tasks"),
                                    count = totalTasksCount,
                                    dotColor = taskDotColor,
                                    onClick = {
                                        selectedSegment = BotPanelSection.Tasks
                                        showBotOverviewSheet = true
                                    },
                                )
                                Box(
                                    modifier = Modifier
                                        .width(0.75.dp)
                                        .height(14.dp)
                                        .background(colors.line),
                                )
                                BotQuietMicroPillSegment(
                                    label = if (KettuStrings.isChinese()) "记忆" else KettuStrings.t("Memory"),
                                    count = if (overviewStats.memoryDegraded) null else overviewStats.memoryCount,
                                    dotColor = when {
                                        overviewStats.memoryDegraded -> colors.warning
                                        pendingMemoryProposals.isNotEmpty() -> colors.attDot
                                        else -> null
                                    },
                                    onClick = {
                                        selectedSegment = BotPanelSection.Memory
                                        showBotOverviewSheet = true
                                    },
                                )
                                Box(
                                    modifier = Modifier
                                        .width(0.75.dp)
                                        .height(14.dp)
                                        .background(colors.line),
                                )
                                BotQuietMicroPillSegment(
                                    label = if (KettuStrings.isChinese()) "文件" else KettuStrings.t("Files"),
                                    count = totalFilesCount,
                                    dotColor = null,
                                    onClick = {
                                        selectedSegment = BotPanelSection.Space
                                        showBotOverviewSheet = true
                                    },
                                )
                            }
                        }
                    }

                    // Offline banner
                    if (!isOnline) {
                        item(key = "bot_offline") {
                            BotStatusBannerCard(
                                icon = KettuIcon.WifiOff,
                                title = KettuStrings.tf("%@ is offline", hostState.name),
                                subtitle = KettuStrings.t("Showing cached chats and tasks until reconnected."),
                                toneColor = colors.ink2,
                                bgColor = colors.subtle,
                                actionLabel = KettuStrings.t("Retry"),
                                onAction = { host.remote?.retry() },
                            )
                        }
                    }

                    // Paused banner
                    if (bot.paused) {
                        item(key = "bot_paused") {
                            val heldCalls = bot.pausedCalls.orEmpty()
                            BotStatusBannerCard(
                                icon = KettuIcon.Pause,
                                title = KettuStrings.t("Bot is paused"),
                                subtitle = if (heldCalls.isNotEmpty()) {
                                    KettuStrings.tf("%lld incoming calls held while paused", heldCalls.size.toLong())
                                } else {
                                    KettuStrings.t("Scheduled triggers and incoming channel replies are paused.")
                                },
                                toneColor = colors.att,
                                bgColor = colors.attTint,
                                actionLabel = if (isOnline) KettuStrings.t("Resume") else null,
                                onAction = { host.setBotPaused(bot.id, false) },
                                secondaryLabel = if (heldCalls.isNotEmpty()) KettuStrings.t("Review") else null,
                                onSecondary = { showPausedCalls = true },
                            )
                        }
                    }

                    // Conversations header ("最近会话 · 共享记忆")
                    item(key = "bot_chats_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (KettuStrings.isChinese()) "最近会话" else KettuStrings.tf("Chats (%lld)", activeChats.size.toLong()),
                                style = KettuType.section.copy(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
                                color = colors.ink2,
                            )
                            Text(
                                text = "· ${KettuStrings.t("One shared memory")}",
                                style = KettuType.tag,
                                color = colors.ink3,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Search bar (when 2+ chats exist or query non-empty)
                    if (allChats.size >= 2 || searchQuery.isNotEmpty()) {
                        item(key = "bot_chat_search") {
                            BotPageSearchField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = KettuStrings.tf("Search %lld chats", allChats.size.toLong()),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }

                    // Default chat section
                    if (visibleDefault != null) {
                        item(key = "section_default_hdr") {
                            BotChatSectionHeader(KettuStrings.t("Default"))
                        }
                        item(key = "default_chat_${visibleDefault.id}") {
                            BotChatRowItem(
                                bot = bot,
                                host = host,
                                hostState = hostState,
                                chat = visibleDefault,
                                isDefault = true,
                                sessionsById = sessionsById,
                                openedSwipeKey = openedSwipeKey,
                                onOpenedSwipeKeyChange = { openedSwipeKey = it },
                                canDismiss = isOnline && canDismissChat(visibleDefault),
                                canDelete = isOnline && canDeleteChat(visibleDefault),
                                isOnline = isOnline,
                                onClick = { onNavigate(AppRoute.BotChat(host.id, bot.id, visibleDefault.id)) },
                                onRename = {
                                    renameText = visibleDefault.title
                                    renamingChat = visibleDefault
                                },
                                onSetDefault = null,
                                onArchive = { archiveWithUndo(visibleDefault) },
                                onRestore = { scope.launch { host.restoreBotChat(bot.id, visibleDefault.id) } },
                                onDelete = { deletingChat = visibleDefault },
                            )
                        }
                    }

                    // Your chats (parallel user chats)
                    if (visibleUserChats.isNotEmpty()) {
                        item(key = "section_user_hdr") {
                            BotChatSectionHeader(KettuStrings.t("Your chats"), count = visibleUserChats.size)
                        }
                        val uniqueUserChats = LazyListKeyUtils.deduplicateByKey(visibleUserChats) { it.id }
                        items(uniqueUserChats, key = { "user_chat_${it.id}" }) { chat ->
                            BotChatRowItem(
                                bot = bot,
                                host = host,
                                hostState = hostState,
                                chat = chat,
                                isDefault = false,
                                sessionsById = sessionsById,
                                openedSwipeKey = openedSwipeKey,
                                onOpenedSwipeKeyChange = { openedSwipeKey = it },
                                canDismiss = isOnline && canDismissChat(chat),
                                canDelete = isOnline && canDeleteChat(chat),
                                isOnline = isOnline,
                                onClick = { onNavigate(AppRoute.BotChat(host.id, bot.id, chat.id)) },
                                onRename = {
                                    renameText = chat.title
                                    renamingChat = chat
                                },
                                onSetDefault = if (isOnline && chat.isDefaultCandidate) {
                                    {
                                        scope.launch {
                                            host.setBotDefaultChat(bot.id, chat.id)
                                                .onSuccess { app.showToast(KettuStrings.t("Set as default chat")) }
                                        }
                                    }
                                } else null,
                                onArchive = { archiveWithUndo(chat) },
                                onRestore = { scope.launch { host.restoreBotChat(bot.id, chat.id) } },
                                onDelete = { deletingChat = chat },
                            )
                        }
                    }

                    // Channel chats (1:1 DM & group chats)
                    if (visibleChannelChats.isNotEmpty()) {
                        item(key = "section_channels_hdr") {
                            BotChatSectionHeader(KettuStrings.t("Channels"), count = visibleChannelChats.size)
                        }
                        val uniqueChannelChats = LazyListKeyUtils.deduplicateByKey(visibleChannelChats) { it.id }
                        items(uniqueChannelChats, key = { "channel_chat_${it.id}" }) { chat ->
                            BotChatRowItem(
                                bot = bot,
                                host = host,
                                hostState = hostState,
                                chat = chat,
                                isDefault = false,
                                sessionsById = sessionsById,
                                openedSwipeKey = openedSwipeKey,
                                onOpenedSwipeKeyChange = { openedSwipeKey = it },
                                canDismiss = isOnline && canDismissChat(chat),
                                canDelete = isOnline && canDeleteChat(chat),
                                isOnline = isOnline,
                                onClick = { onNavigate(AppRoute.BotChat(host.id, bot.id, chat.id)) },
                                onRename = {
                                    renameText = chat.title
                                    renamingChat = chat
                                },
                                onSetDefault = null,
                                onArchive = { archiveWithUndo(chat) },
                                onRestore = { scope.launch { host.restoreBotChat(bot.id, chat.id) } },
                                onDelete = { deletingChat = chat },
                            )
                        }
                    }

                    // Collapsible Archived chats section
                    if (visibleArchivedChats.isNotEmpty()) {
                        item(key = "section_archived_toggle") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { archivedExpanded = !archivedExpanded }
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                KettuIconView(
                                    icon = if (archivedExpanded) KettuIcon.ChevronDown else KettuIcon.ChevronRight,
                                    size = 13.dp,
                                    tint = colors.ink3,
                                )
                                Text(
                                    text = KettuStrings.tf("Archived chats (%lld)", visibleArchivedChats.size.toLong()),
                                    style = KettuType.section.copy(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
                                    color = colors.ink3,
                                )
                            }
                        }
                        if (archivedExpanded || trimmedQuery.isNotEmpty()) {
                            val uniqueArchivedChats = LazyListKeyUtils.deduplicateByKey(visibleArchivedChats) { it.id }
                            items(uniqueArchivedChats, key = { "archived_chat_${it.id}" }) { chat ->
                                BotChatRowItem(
                                    bot = bot,
                                    host = host,
                                    hostState = hostState,
                                    chat = chat,
                                    isDefault = false,
                                    sessionsById = sessionsById,
                                    openedSwipeKey = openedSwipeKey,
                                    onOpenedSwipeKeyChange = { openedSwipeKey = it },
                                    canDismiss = false,
                                    canDelete = isOnline,
                                    isOnline = isOnline,
                                    onClick = { onNavigate(AppRoute.BotChat(host.id, bot.id, chat.id)) },
                                    onRename = null,
                                    onSetDefault = null,
                                    onArchive = {},
                                    onRestore = {
                                        scope.launch {
                                            host.restoreBotChat(bot.id, chat.id)
                                                .onSuccess { app.showToast(KettuStrings.t("Chat restored")) }
                                        }
                                    },
                                    onDelete = { deletingChat = chat },
                                )
                            }
                        }
                    }

                        if (trimmedQuery.isNotEmpty() &&
                            visibleDefault == null &&
                            visibleUserChats.isEmpty() &&
                            visibleChannelChats.isEmpty() &&
                            visibleArchivedChats.isEmpty()
                        ) {
                            item(key = "no_matches") {
                                BotDetailEmptyStage(
                                    icon = KettuIcon.Search,
                                    title = KettuStrings.t("No matching chats"),
                                    subtitle = KettuStrings.t("Try a different search term."),
                                )
                            }
                        }
                    }

                    // Unified floating warm-focus composer matching Home Launcher (NO extra "新话题" chip!)
                    val canSendLauncher = launcherDraft.isNotBlank() && isOnline && !launcherSending && !bot.paused
                    ComposerBottomBackdrop(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .imePadding()
                            .onSizeChanged { composerHeightPx = it.height },
                        fadeHeight = 16.dp,
                        surfaceColor = colors.app,
                        applyBottomInsets = true,
                    ) {
                        KettuGlassComposerTray(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .alpha(if (isOnline && !bot.paused) 1f else 0.55f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 5.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp)
                                        .heightIn(min = 36.dp, max = 132.dp),
                                ) {
                                    if (launcherDraft.isEmpty()) {
                                        Text(
                                            text = if (KettuStrings.isChinese()) {
                                                "给 ${bot.name} 发消息或交代一个任务…"
                                            } else {
                                                KettuStrings.tf("Message %@…", bot.name)
                                            },
                                            style = KettuType.body,
                                            color = colors.faint,
                                        )
                                    }
                                    BasicTextField(
                                        value = launcherDraft,
                                        onValueChange = { launcherDraft = it },
                                        enabled = isOnline && !bot.paused && !launcherSending,
                                        textStyle = KettuType.body.copy(color = colors.ink),
                                        cursorBrush = SolidColor(colors.control),
                                        maxLines = 5,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        keyboardActions = KeyboardActions(
                                            onSend = { if (canSendLauncher) sendFromFocusedLauncher() },
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    ComposerPlusButton(
                                        contentDescription = KettuStrings.t("Quick dispatch"),
                                        enabled = isOnline && !launcherSending,
                                        onClick = { showQuickDispatch = true },
                                    )

                                    composerModeOption?.let { modeOpt ->
                                        val modeVal = (modeOpt.value as? ConfigValue.Text)?.value.orEmpty()
                                        val modeLabel = modeOpt.choices
                                            ?.firstOrNull { it.value == modeVal }
                                            ?.name
                                            ?: modeOpt.valueName
                                        ComposerModeIconButton(
                                            modeValue = modeVal,
                                            modeName = modeLabel,
                                            open = showLauncherModeSheet,
                                            enabled = isOnline && !launcherSending,
                                            onClick = { showLauncherModeSheet = true },
                                        )
                                    }

                                    Spacer(Modifier.weight(1f))

                                    ModelComposerPill(
                                        agentId = composerAgentId,
                                        modelName = defaultModelLabel,
                                        origin = activeLauncherModelOrigin,
                                        activeSpeed = activeSpeedVal,
                                        effortLabel = activeEffortLabel,
                                        ultracodeOn = false,
                                        compactSpeed = true,
                                        online = isOnline,
                                        open = showLauncherModelSheet,
                                        onClick = { showLauncherModelSheet = true },
                                    )

                                    val sendInteraction = remember { MutableInteractionSource() }
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .semantics {
                                                contentDescription = KettuStrings.t("Send")
                                                role = Role.Button
                                            }
                                            .clip(CircleShape)
                                            .clickable(
                                                interactionSource = sendInteraction,
                                                indication = null,
                                                enabled = canSendLauncher,
                                            ) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                sendFromFocusedLauncher()
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (launcherSending) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.inkFill),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                DotMatrix(size = 14.dp, color = colors.onFill, animated = true)
                                            }
                                        } else {
                                            ComposerSendFace(
                                                face = if (canSendLauncher) SendFace.Send else SendFace.Idle,
                                                modifier = Modifier.kettuPressScale(
                                                    pressedScale = 0.90f,
                                                    enabled = canSendLauncher,
                                                    interactionSource = sendInteraction,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }

    // Quiet on-demand frosted sheet opened from [● 任务 N | 记忆 N | 文件 N] micro-pill
    if (showBotOverviewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBotOverviewSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.app,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = bot.name,
                        style = KettuType.navTitle,
                        color = colors.ink,
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.subtle)
                            .clickable { showBotOverviewSheet = false },
                        contentAlignment = Alignment.Center,
                    ) {
                        KettuIconView(icon = KettuIcon.Close, size = 14.dp, tint = colors.ink2)
                    }
                }
                BotAVSegmentedBar(
                    selected = selectedSegment,
                    onSelect = { selectedSegment = it },
                    waitingTasksCount = waitingTasksCount,
                    memoryProposalsCount = pendingMemoryProposals.size,
                )
                BotAVSegmentPreview(
                    app = app,
                    host = host,
                    bot = bot,
                    selected = selectedSegment,
                    taskSections = taskSections,
                    memoryEntries = memoryEntries,
                    memoryProposals = pendingMemoryProposals,
                    memoryOverview = memoryOverview,
                    memoryTotalCount = overviewStats.memoryCount,
                    spaceList = spaceList,
                    isOnline = isOnline,
                    onNavigate = { route ->
                        showBotOverviewSheet = false
                        onNavigate(route)
                    },
                    onOpenFull = { sec ->
                        showBotOverviewSheet = false
                        onNavigate(AppRoute.BotPanel(host.id, bot.id, sec))
                    },
                    onOpenTask = { reqId ->
                        showBotOverviewSheet = false
                        onNavigate(AppRoute.BotTaskDetail(host.id, bot.id, reqId))
                    },
                    onOpenChat = { cid ->
                        showBotOverviewSheet = false
                        onNavigate(AppRoute.BotChat(host.id, bot.id, cid))
                    },
                    onOpenSession = { sid ->
                        showBotOverviewSheet = false
                        onNavigate(AppRoute.Session(SessionRef(host.id, sid)))
                    },
                    onOpenPausedCalls = {
                        showBotOverviewSheet = false
                        showPausedCalls = true
                    },
                    onMemoryChanged = ::reloadMemories,
                )
            }
        }
    }

    if (showLauncherModelSheet) {
        ModelPickerSheet(
            agentId = composerAgentId,
            host = host,
            options = composerModelOptions,
            running = false,
            isOnline = isOnline,
            loading = false,
            activeProvider = activeLauncherProvider,
            baseProvider = activeLauncherProvider,
            hasTurns = false,
            onPickProvider = { selection ->
                val officialDisabled = host.isOfficialDisabled(composerAgentId)
                if (selection.provider != null || !officialDisabled) {
                    launcherProvider = if (selection.provider != null) {
                        SessionProviderArg.Provider(
                            SessionProviderView(
                                providerId = selection.provider.id,
                                model = selection.modelId,
                                protocol = selection.protocol,
                            ),
                        )
                    } else {
                        SessionProviderArg.Official
                    }
                    if (selection.provider == null) {
                        val modelOpt = composerModelOptions
                            .firstOrNull { it.category == ConfigOption.Category.MODEL && !it.isBoolean }
                        if (modelOpt != null) {
                            launcherPicks = launcherPicks + (modelOpt.id to ConfigValue.Text(selection.modelId))
                        }
                    }
                }
            },
            onSetOption = { optId, value ->
                launcherPicks = launcherPicks + (optId to value)
            },
            onSwitchAgent = { nextAgentId ->
                launcherAgentOverride = if (nextAgentId == bot.agentId) null else nextAgentId
                launcherPicks = emptyMap()
                launcherProvider = null
                showLauncherModelSheet = false
            },
            onDismiss = { showLauncherModelSheet = false },
        )
    }

    if (showLauncherModeSheet && composerModeOption != null) {
        val ceiling = bot.chatCeiling(defaultChat)
        PermissionModeSheet(
            option = composerModeOption,
            running = false,
            isAllowed = { value -> BotPermissionMode.isAllowed(composerAgentId, value, ceiling) },
            onSelect = { value ->
                launcherPicks = launcherPicks + (composerModeOption.id to ConfigValue.Text(value))
                showLauncherModeSheet = false
            },
            onDismiss = { showLauncherModeSheet = false },
        )
    }

    // Rename chat dialog
    renamingChat?.let { target ->
        AlertDialog(
            onDismissRequest = { renamingChat = null },
            containerColor = colors.card,
            title = { Text(KettuStrings.t("Rename chat"), style = KettuType.navTitle, color = colors.ink) },
            text = {
                KettuDialogTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    placeholder = KettuStrings.t("Chat title"),
                    singleLine = true,
                )
            },
            dismissButton = {
                TextButton(onClick = { renamingChat = null }) {
                    Text(KettuStrings.t("Cancel"), color = colors.ink2)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clean = renameText.trim()
                        renamingChat = null
                        if (clean.isNotEmpty()) {
                            scope.launch {
                                host.renameBotChat(bot.id, target.id, clean)
                                    .onFailure { app.showToast(it.message ?: KettuStrings.t("Rename failed")) }
                            }
                        }
                    },
                ) {
                    Text(KettuStrings.t("Save"), color = colors.control)
                }
            },
        )
    }

    // Delete chat confirmation with RowDust dissolve
    deletingChat?.let { target ->
        val displayTitle = chatDisplayTitle(target, bot, sessionsById)
        AlertDialog(
            onDismissRequest = { deletingChat = null },
            containerColor = colors.card,
            title = { Text(KettuStrings.t("Delete chat?"), style = KettuType.navTitle, color = colors.ink) },
            text = {
                Text(
                    text = KettuStrings.tf("This permanently deletes “%@”.", displayTitle),
                    style = KettuType.body,
                    color = colors.ink2,
                )
            },
            dismissButton = {
                TextButton(onClick = { deletingChat = null }) {
                    Text(KettuStrings.t("Cancel"), color = colors.ink2)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cid = target.id
                        deletingChat = null
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (dustCoordinator != null) {
                            dustCoordinator.deleteBotChat(
                                host = host,
                                botId = bot.id,
                                chatId = cid,
                                context = context,
                                onError = { app.showToast(it) },
                            )
                        } else {
                            app.launchPersistentAction {
                                host.deleteBotChat(bot.id, cid)
                                    .onFailure { app.showToast(it.message ?: KettuStrings.t("Delete failed")) }
                            }
                        }
                    },
                ) {
                    Text(KettuStrings.t("Delete"), color = colors.dangerStrong)
                }
            },
        )
    }

    if (showPausedCalls) {
        BotPausedCallsSheet(
            bot = bot,
            isOnline = isOnline,
            onResume = {
                showPausedCalls = false
                host.setBotPaused(bot.id, false)
            },
            onDismiss = { showPausedCalls = false },
        )
    }

    if (showQuickDispatch) {
        BotQuickDispatchSheet(
            app = app,
            host = host,
            bot = bot,
            onDispatched = { req ->
                showQuickDispatch = false
                app.showToast(KettuStrings.tf("Dispatched “%@”", req.title.ifBlank { KettuStrings.t("Bot task") }))
                onNavigate(AppRoute.BotTaskDetail(host.id, bot.id, req.id))
            },
            onDismiss = { showQuickDispatch = false },
        )
    }
}

@Composable
private fun BotQuietMicroPillSegment(
    label: String,
    count: Int?,
    dotColor: Color?,
    onClick: () -> Unit,
) {
    val colors = Palette.colors
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
        Text(
            text = label,
            style = KettuType.tag.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Medium),
            color = colors.ink2,
        )
        if (count != null) {
            Text(
                text = count.toString(),
                style = KettuType.tag.copy(
                    fontSize = 12.sp,
                    fontWeight = if (count > 0) FontWeight.SemiBold else FontWeight.Medium,
                ).tabular,
                color = if (count > 0) colors.ink else colors.faint,
            )
        }
    }
}

@Composable
private fun BotPageTopBar(
    bot: BotView,
    hostName: String,
    isOnline: Boolean,
    hasMemoryProposals: Boolean,
    moreMenuOpen: Boolean,
    onMoreMenuChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onNewChat: () -> Unit,
    onQuickDispatch: () -> Unit,
    onOpenWorkRecord: () -> Unit,
    onTogglePause: () -> Unit,
) {
    val colors = Palette.colors
    val statusDotColor = when {
        !isOnline -> colors.faint
        bot.paused -> colors.warning
        else -> colors.online
    }
    val statusWord = when {
        !isOnline -> if (KettuStrings.isChinese()) "离线" else KettuStrings.t("Offline")
        bot.paused -> if (KettuStrings.isChinese()) "已暂停" else KettuStrings.t("Paused")
        else -> if (KettuStrings.isChinese()) "在线" else KettuStrings.t("Online")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .topSafeInsetPadding()
            .height(54.dp)
            .padding(horizontal = 8.dp),
    ) {
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            SessionBackButton(
                otherWaitingCount = 0,
                onClick = onBack,
            )
        }

        // Centered frosted host status capsule: [ ● PC · 在线 ]
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .kettuGlass(
                    shape = CircleShape,
                    style = KettuGlassStyle.Surface,
                    tint = if (colors.isDark) StarryTokens.DarkGlassPillTint.copy(alpha = 0.56f) else colors.card,
                    borderColor = if (colors.isDark) Color.Unspecified else colors.line,
                    borderWidth = 0.75.dp,
                    shadowElevation = if (colors.isDark) 6.dp else 2.dp,
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(statusDotColor),
            )
            Text(
                text = "${hostName.ifBlank { KettuStrings.t("Computer") }} · $statusWord",
                style = KettuType.tag.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Medium),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp),
            )
        }

        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            KettuGlassIconButton(
                icon = KettuIcon.More,
                contentDescription = KettuStrings.t("More"),
                onClick = { onMoreMenuChange(true) },
                tint = colors.ink2,
                showActivityDot = hasMemoryProposals,
                activityDotColor = colors.attDot,
                hazeState = null,
            )
            DropdownMenu(
                expanded = moreMenuOpen,
                onDismissRequest = { onMoreMenuChange(false) },
                containerColor = colors.raised,
            ) {
                DropdownMenuItem(
                    text = { Text(KettuStrings.t("Quick dispatch…"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.ink) },
                    leadingIcon = { KettuIconView(icon = KettuIcon.Bolt, size = 16.dp, tint = colors.ink) },
                    enabled = isOnline,
                    onClick = {
                        onMoreMenuChange(false)
                        onQuickDispatch()
                    },
                )
                DropdownMenuItem(
                    text = { Text(KettuStrings.t("Work record"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.ink) },
                    leadingIcon = { KettuIconView(icon = KettuIcon.History, size = 16.dp, tint = colors.ink) },
                    onClick = {
                        onMoreMenuChange(false)
                        onOpenWorkRecord()
                    },
                )
                DropdownMenuItem(
                    text = { Text(KettuStrings.t("New chat"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.ink) },
                    leadingIcon = { KettuIconView(icon = KettuIcon.NewSession, size = 16.dp, tint = colors.ink) },
                    enabled = isOnline,
                    onClick = {
                        onMoreMenuChange(false)
                        onNewChat()
                    },
                )
                HorizontalDivider(thickness = 0.5.dp, color = colors.line)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (bot.paused) KettuStrings.tf("Resume %@", bot.name) else KettuStrings.tf("Pause %@", bot.name),
                            style = KettuType.rowTitle.copy(fontSize = 14.5.sp),
                            color = colors.ink,
                        )
                    },
                    leadingIcon = {
                        KettuIconView(
                            icon = if (bot.paused) KettuIcon.Play else KettuIcon.Pause,
                            size = 16.dp,
                            tint = colors.ink,
                        )
                    },
                    enabled = isOnline,
                    onClick = {
                        onMoreMenuChange(false)
                        onTogglePause()
                    },
                )
                DropdownMenuItem(
                    text = { Text(KettuStrings.t("Settings"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.ink) },
                    leadingIcon = { KettuIconView(icon = KettuIcon.Settings, size = 16.dp, tint = colors.ink) },
                    onClick = {
                        onMoreMenuChange(false)
                        onOpenSettings()
                    },
                )
            }
        }
    }
}

@Composable
private fun BotStatusBannerCard(
    icon: KettuIcon,
    title: String,
    subtitle: String,
    toneColor: Color,
    bgColor: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    val colors = Palette.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(0.5.dp, colors.lineSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KettuIconView(icon = icon, size = 16.dp, tint = toneColor)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = KettuType.facts.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                Text(
                    text = subtitle,
                    style = KettuType.tag,
                    color = colors.ink2,
                )
            }
            if (secondaryLabel != null && onSecondary != null) {
                Text(
                    text = secondaryLabel,
                    style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.card)
                        .clickable(onClick = onSecondary)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
            if (actionLabel != null && onAction != null) {
                Text(
                    text = actionLabel,
                    style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.control,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.card)
                        .clickable(onClick = onAction)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun BotChatSectionHeader(
    title: String,
    count: Int? = null,
) {
    val colors = Palette.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = KettuType.section.copy(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
            color = colors.ink3,
        )
        if (count != null && count > 0) {
            Text(text = count.toString(), style = KettuType.tag, color = colors.faint)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BotChatRowItem(
    bot: BotView,
    host: HostModel,
    hostState: HostUiState,
    chat: BotChat,
    isDefault: Boolean,
    sessionsById: Map<String, SessionSummary>,
    openedSwipeKey: String?,
    onOpenedSwipeKeyChange: (String?) -> Unit,
    canDismiss: Boolean,
    canDelete: Boolean,
    isOnline: Boolean,
    onClick: () -> Unit,
    onRename: (() -> Unit)?,
    onSetDefault: (() -> Unit)?,
    onArchive: () -> Unit,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = Palette.colors
    val haptic = LocalHapticFeedback.current
    var menuOpen by remember(chat.id) { mutableStateOf(false) }

    val session = chat.sessionId?.let { sessionsById[it] }
    val isRunning = session?.status?.isRunning == true
    val isWaiting = session != null && (session.attention == SessionAttention.PERMISSION || session.permissionCount > 0)
    val isUnread = chat.unread == true || session?.attention == SessionAttention.UNREAD
    val title = chatDisplayTitle(chat, bot, sessionsById)
    val preview = chatPreviewText(chat, sessionsById)
    val timeText = BotV2Labels.formatRelativeTime(
        (session?.updatedAt ?: chat.updatedAt).takeIf { it > 0.0 },
    )
    val channelBadge = remember(chat.channel, hostState.botChannels) {
        val chKey = chat.channel?.channelKey ?: return@remember null
        val chView = hostState.botChannels.firstOrNull { it.channelKey == chKey }
        chView?.displayShortLabel ?: chKey.substringAfterLast(':')
    }

    val trailingActions = buildList {
        if (chat.archived && isOnline) {
            add(
                SwipeRowAction(
                    icon = KettuIcon.Undo,
                    label = KettuStrings.t("Restore"),
                    backgroundColor = colors.control,
                    onClick = onRestore,
                ),
            )
        } else if (canDismiss) {
            add(
                SwipeRowAction(
                    icon = KettuIcon.Archive,
                    label = if (chat.kind == BotChatKind.CHANNEL) KettuStrings.t("Close") else KettuStrings.t("Archive"),
                    backgroundColor = colors.info,
                    onClick = onArchive,
                ),
            )
        }
        if (canDelete) {
            add(
                SwipeRowAction(
                    icon = KettuIcon.Trash,
                    label = KettuStrings.t("Delete"),
                    backgroundColor = colors.danger,
                    onClick = onDelete,
                ),
            )
        }
    }

    val dustKey = DustKey.botChat(host.id, bot.id, chat.id)
    val rowShape = RoundedCornerShape(14.dp)

    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
        SwipeRevealRow(
            itemKey = "botchat_${chat.id}",
            openedKey = openedSwipeKey,
            onOpenedKeyChange = onOpenedSwipeKeyChange,
            trailingActions = trailingActions,
            contentBackground = colors.card,
            idleBackground = Color.Transparent,
            modifier = Modifier
                .clip(rowShape)
                .dustAnchor(key = dustKey, part = DustPart.Primary, background = colors.app),
        ) { isRevealed, close ->
            Box {
                Surface(
                    shape = rowShape,
                    color = if (colors.isDark) StarryTokens.DarkGlassCardTint.copy(alpha = 0.72f) else colors.card,
                    border = BorderStroke(0.75.dp, colors.line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .swipeRevealSemantics()
                        .combinedClickable(
                            onClick = {
                                if (isRevealed) close() else onClick()
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                menuOpen = true
                            },
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (chat.archived) 0.72f else 1f)
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                            when {
                                isRunning -> DotMatrix(size = 14.dp, color = colors.fox, animated = true)
                                isWaiting -> Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(colors.attDot),
                                )
                                isUnread -> Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(colors.control),
                                )
                                chat.kind == BotChatKind.CHANNEL -> KettuIconView(
                                    icon = if (chat.isOutsideGroup) KettuIcon.Users else KettuIcon.Plug,
                                    size = 16.dp,
                                    tint = colors.ink3,
                                )
                                else -> KettuIconView(
                                    icon = KettuIcon.Chat,
                                    size = 16.dp,
                                    tint = if (isDefault) colors.control else colors.ink3,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = title,
                                    style = KettuType.rowTitle.copy(
                                        fontSize = 15.sp,
                                        fontWeight = if (isUnread || isWaiting) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (channelBadge != null) {
                                    BotMiniTag(
                                        text = channelBadge,
                                        fg = colors.info,
                                        bg = colors.infoTint,
                                    )
                                }
                                if (chat.isOutsideGroup) {
                                    BotMiniTag(
                                        text = KettuStrings.t("Group"),
                                        fg = colors.ink2,
                                        bg = colors.subtle,
                                    )
                                }
                            }
                            if (preview.isNotBlank()) {
                                Text(
                                    text = preview,
                                    style = KettuType.facts,
                                    color = colors.ink3,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (timeText.isNotBlank()) {
                                Text(text = timeText, style = KettuType.tag.tabular, color = colors.faint)
                            }
                            if (isWaiting) {
                                Text(
                                    text = KettuStrings.t("Needs you"),
                                    style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.att,
                                )
                            }
                        }
                    }
                }

                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = colors.raised,
                ) {
                    if (onRename != null && isOnline) {
                        DropdownMenuItem(
                            text = { Text(KettuStrings.t("Rename"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.ink) },
                            leadingIcon = { KettuIconView(icon = KettuIcon.Edit, size = 16.dp, tint = colors.ink) },
                            onClick = {
                                menuOpen = false
                                onRename()
                            },
                        )
                    }
                    if (onSetDefault != null) {
                        DropdownMenuItem(
                            text = { Text(KettuStrings.t("Set as default chat"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.ink) },
                            leadingIcon = { KettuIconView(icon = KettuIcon.Home, size = 16.dp, tint = colors.ink) },
                            onClick = {
                                menuOpen = false
                                onSetDefault()
                            },
                        )
                    }
                    if (chat.archived && isOnline) {
                        DropdownMenuItem(
                            text = { Text(KettuStrings.t("Restore"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.ink) },
                            leadingIcon = { KettuIconView(icon = KettuIcon.Undo, size = 16.dp, tint = colors.ink) },
                            onClick = {
                                menuOpen = false
                                onRestore()
                            },
                        )
                    } else if (canDismiss) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (chat.kind == BotChatKind.CHANNEL) KettuStrings.t("Close chat") else KettuStrings.t("Archive"),
                                    style = KettuType.rowTitle.copy(fontSize = 14.5.sp),
                                    color = colors.ink,
                                )
                            },
                            leadingIcon = { KettuIconView(icon = KettuIcon.Archive, size = 16.dp, tint = colors.ink) },
                            onClick = {
                                menuOpen = false
                                onArchive()
                            },
                        )
                    }
                    if (canDelete) {
                        HorizontalDivider(thickness = 0.5.dp, color = colors.line)
                        DropdownMenuItem(
                            text = { Text(KettuStrings.t("Delete"), style = KettuType.rowTitle.copy(fontSize = 14.5.sp), color = colors.dangerStrong) },
                            leadingIcon = { KettuIconView(icon = KettuIcon.Trash, size = 16.dp, tint = colors.dangerStrong) },
                            onClick = {
                                menuOpen = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BotPageSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = Palette.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .preserveFocusOnTap()
            .clip(shape)
            .background(colors.card)
            .border(0.5.dp, colors.line, shape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KettuIconView(icon = KettuIcon.Search, size = 15.dp, tint = colors.faint)
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(placeholder, style = KettuType.facts.copy(fontSize = 14.5.sp), color = colors.faint)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = KettuType.facts.copy(fontSize = 14.5.sp, color = colors.ink),
                cursorBrush = SolidColor(colors.control),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            KettuIconView(
                icon = KettuIcon.XCircle,
                size = 15.dp,
                tint = colors.faint,
                modifier = Modifier.clickable { onValueChange("") },
            )
        }
    }
}

/** Modal sheet listing incoming external calls held while a Bot is paused. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotPausedCallsSheet(
    bot: BotView,
    isOnline: Boolean,
    onResume: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = Palette.colors
    val calls = bot.pausedCalls.orEmpty()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.app,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = KettuStrings.t("Held while paused"),
                    style = KettuType.navTitle.copy(fontSize = 17.sp),
                    color = colors.ink,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onDismiss) {
                    Text(KettuStrings.t("Done"), color = colors.control)
                }
            }
            if (calls.isEmpty()) {
                Text(
                    text = KettuStrings.t("No calls were held while paused."),
                    style = KettuType.facts,
                    color = colors.ink3,
                )
            } else {
                BotFormSectionCard {
                    calls.forEachIndexed { idx, call ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                BotMiniTag(
                                    text = if (call.source == BotPausedCall.Source.WEBHOOK) {
                                        KettuStrings.t("Webhook")
                                    } else {
                                        KettuStrings.t("Channel")
                                    },
                                    fg = colors.info,
                                    bg = colors.infoTint,
                                )
                                Text(
                                    text = call.chatTitle?.takeIf { it.isNotBlank() } ?: call.title.ifBlank { bot.name },
                                    style = KettuType.facts.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = BotV2Labels.formatRelativeTime(call.at),
                                    style = KettuType.tag.tabular,
                                    color = colors.faint,
                                )
                            }
                            if (call.text.isNotBlank()) {
                                Text(
                                    text = call.text,
                                    style = KettuType.facts,
                                    color = colors.ink2,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (idx < calls.lastIndex) {
                            HorizontalDivider(thickness = 0.5.dp, color = colors.lineSubtle)
                        }
                    }
                }
            }
            if (isOnline && bot.paused) {
                KettuButton(
                    text = KettuStrings.t("Resume Bot"),
                    icon = KettuIcon.Play,
                    style = KettuButtonStyle.Primary,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onResume,
                )
            }
        }
    }
}

internal fun chatDisplayTitle(
    chat: BotChat,
    bot: BotView,
    sessionsById: Map<String, SessionSummary>,
): String {
    chat.title.trim().takeIf { it.isNotEmpty() }?.let { return it }
    chat.channel?.chatTitle?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
    chat.sessionId?.let { sid ->
        sessionsById[sid]?.title?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
    }
    return if (bot.isDefaultChat(chat)) {
        KettuStrings.tf("Chat with %@", bot.name)
    } else {
        KettuStrings.t("New chat")
    }
}

internal fun chatPreviewText(
    chat: BotChat,
    sessionsById: Map<String, SessionSummary>,
): String {
    val session = chat.sessionId?.let { sessionsById[it] }
    if (session != null) {
        if (session.attention == SessionAttention.PERMISSION || session.permissionCount > 0) {
            return KettuStrings.t("Waiting for your approval")
        }
        BackgroundWords.of(session)?.let { return it }
        if (session.status.isRunning) return KettuStrings.t("Working…")
        val sessionTitle = session.title?.trim().orEmpty()
        if (sessionTitle.isNotEmpty() && sessionTitle != chat.title) return sessionTitle
    }
    return if (chat.sessionId == null) {
        KettuStrings.t("Start a conversation")
    } else {
        ""
    }
}
