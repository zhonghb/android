package sh.kettu.android.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import sh.kettu.android.app.AppModel
import sh.kettu.android.app.AppRoute
import sh.kettu.android.app.HostModel
import sh.kettu.android.app.HostUiState
import sh.kettu.android.app.KettuStrings
import sh.kettu.android.app.NewSessionTarget
import sh.kettu.android.theme.AppearanceMode
import sh.kettu.android.theme.HostSystemIcon
import sh.kettu.android.theme.KettuIcon
import sh.kettu.android.theme.KettuIconView
import sh.kettu.android.theme.KettuType
import sh.kettu.android.theme.Palette
import sh.kettu.android.theme.rememberThemeStore
import sh.kettu.android.ui.bots.BotAvatarView
import sh.kettu.android.ui.bots.BotQuickDispatchSheet
import sh.kettu.android.ui.bots.ScopedBotItem
import sh.kettu.android.ui.bots.buildOrderedScopedBots
import sh.kettu.android.ui.bots.filterBotWaitingEntries
import sh.kettu.android.ui.common.AccountAvatar
import sh.kettu.android.ui.common.AttentionDot
import sh.kettu.android.ui.common.DotMatrix
import sh.kettu.android.ui.common.HostLinkVisual
import sh.kettu.android.ui.common.KettuButton
import sh.kettu.android.ui.common.KettuButtonStyle
import sh.kettu.android.ui.common.KettuGlassIconButton
import sh.kettu.android.ui.common.KettuGlassStyle
import sh.kettu.android.ui.common.LocalKettuHazeState
import sh.kettu.android.ui.common.ModalBottomSheet
import sh.kettu.android.ui.common.PHONE_TOP_BAR_HEIGHT_DP
import sh.kettu.android.ui.common.ProvideDismissFocusOnTapOutside
import sh.kettu.android.ui.common.StarryGalaxyBackdrop
import sh.kettu.android.ui.common.StarryGlassCard
import sh.kettu.android.ui.common.StarryTokens
import sh.kettu.android.ui.common.collectKeyedHostStates
import sh.kettu.android.ui.common.isSystemAnimationEnabled
import sh.kettu.android.ui.common.kettuGlass
import sh.kettu.android.ui.common.kettuHazeSource
import sh.kettu.android.ui.common.kettuPressScale
import sh.kettu.android.ui.common.rememberKettuHaptics
import sh.kettu.android.ui.common.rememberKettuHazeState
import sh.kettu.android.ui.common.rememberTopSafeInsetDp
import sh.kettu.android.ui.common.topSafeInsetPadding
import sh.kettu.android.ui.composer.ComposerBottomBackdrop
import sh.kettu.android.ui.composer.ComposerSendFace
import sh.kettu.android.ui.composer.KettuGlassComposerTray
import sh.kettu.android.ui.composer.SendFace
import sh.kettu.android.ui.hosts.DamagedPairingsCard
import sh.kettu.android.ui.main.OverviewGlassActionButton
import sh.kettu.android.ui.newsession.NewSessionScreen
import sh.kettu.android.ui.requests.FloatingRequestBar
import sh.kettu.android.ui.requests.rememberGlobalWaitingEntries
import sh.kettu.kit.account.AccountProfile
import sh.kettu.kit.model.BotStatus
import sh.kettu.kit.model.UserContent

private enum class StarryLauncherTab {
    Sessions,
    Bots,
}

/**
 * Centered starry Milky Way launcher home (Plan B refined):
 * - Floating top bar: `48dp` left `☰` drawer trigger | centered 2-segment `[ Sessions | Bots ]`
 *   frosted glass capsule (Workflows tucked into drawer) | right Overview (blocking badge) or `+` New Bot
 * - Left frosted glass Workspace Drawer (`gesturesEnabled = drawerState.isOpen` so left-edge swipe
 *   never fights Android 14+ predictive back; `BackHandler` closes drawer first)
 * - Horizontal swiping via [HorizontalPager] switches between `Sessions` and `Bots` while sliding
 *   the active indicator inside the top capsule in lockstep
 * - `Sessions` tab delegates directly to [NewSessionScreen] in `embeddedLauncherMode = true`
 * - `Bots` tab presents centered Bots hero, warm-highlighted Needs-You card, inset-grouped Bots list
 *   (tapping pushes the Option 2 Bot Focused Launcher), and floating `@Bot` quick-dispatch composer
 */
@Composable
fun StarryLauncherScreen(
    app: AppModel,
    hosts: List<HostModel>,
    profile: AccountProfile?,
    onNavigate: (AppRoute) -> Unit,
) {
    val colors = Palette.colors
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val haptics = rememberKettuHaptics()
    val animationsEnabled = remember(context) { isSystemAnimationEnabled(context) }
    val ui by app.state.collectAsState()
    val themeStore = rememberThemeStore()
    val themeState by themeStore.state.collectAsState()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val pagerState = rememberPagerState(
        initialPage = StarryLauncherTab.Sessions.ordinal,
        pageCount = { StarryLauncherTab.entries.size },
    )
    val activeTab by remember {
        derivedStateOf {
            val idx = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                .roundToInt()
                .coerceIn(0, StarryLauncherTab.entries.lastIndex)
            StarryLauncherTab.entries[idx]
        }
    }

    fun selectTab(tab: StarryLauncherTab) {
        if (pagerState.targetPage == tab.ordinal && !pagerState.isScrollInProgress) return
        scope.launch {
            if (animationsEnabled) {
                pagerState.animateScrollToPage(tab.ordinal)
            } else {
                pagerState.scrollToPage(tab.ordinal)
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { activeTab }
            .distinctUntilChanged()
            .drop(1)
            .collect { haptics.segmentTick() }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .drop(1)
            .collect { focusManager.clearFocus() }
    }

    val hostPairs = collectKeyedHostStates(hosts)
    val orderedBots = remember(hostPairs, ui.pinnedBots, ui.botSortMode) {
        buildOrderedScopedBots(
            scopedHostPairs = hostPairs,
            pinnedBots = ui.pinnedBots,
            sortMode = ui.botSortMode,
        )
    }
    val botsWaitingCount = remember(orderedBots) {
        orderedBots.sumOf { maxOf(it.bot.totalWaitingCount, if (it.bot.effectiveStatus == BotStatus.NEEDS_YOU) 1 else 0) }
    }
    val botsRunningCount = remember(orderedBots) { orderedBots.sumOf { it.bot.activeCount } }
    val primaryOnlineHost = remember(hostPairs) {
        hostPairs.firstOrNull { it.second.effectiveLinkVisual() == HostLinkVisual.Online }?.first
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val hazeState = rememberKettuHazeState()
    val statusBarTop = rememberTopSafeInsetDp()
    val topBarClearance = statusBarTop + PHONE_TOP_BAR_HEIGHT_DP.dp

    ModalNavigationDrawer(
        drawerState = drawerState,
        // Avoid left-edge swipe conflict with Android 14+ predictive back when drawer is closed.
        gesturesEnabled = drawerState.isOpen,
        scrimColor = if (colors.isDark) Color.Black.copy(alpha = 0.56f) else colors.scrim,
        drawerContent = {
            StarryWorkspaceDrawerSheet(
                hostPairs = hostPairs,
                profile = profile,
                hostFilter = ui.hostFilter,
                canToggleAppearance = themeState.pinnedMode == null,
                onToggleAppearance = {
                    app.setAppearance(if (colors.isDark) AppearanceMode.Light else AppearanceMode.Dark)
                    scope.launch { drawerState.close() }
                },
                onNavigateAndClose = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                },
                onSwitchToClassicHome = {
                    scope.launch { drawerState.close() }
                    app.setUseStarryLauncher(false)
                },
                onCloseDrawer = { scope.launch { drawerState.close() } },
            )
        },
    ) {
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

                // Swipeable launcher tabs: Sessions (0) <-> Bots (1).
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    userScrollEnabled = drawerState.isClosed,
                    key = { StarryLauncherTab.entries[it].name },
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    when (StarryLauncherTab.entries[page]) {
                        StarryLauncherTab.Sessions -> {
                            NewSessionScreen(
                                app = app,
                                target = NewSessionTarget(hostId = ui.hostFilter),
                                onBack = {},
                                onNavigate = onNavigate,
                                embeddedLauncherMode = true,
                                topContentPadding = topBarClearance,
                                onOpenProjectsTree = { onNavigate(AppRoute.ProjectsTree) },
                                onOpenArtifacts = { onNavigate(AppRoute.ArtifactsList) },
                                aboveComposerSlot = {
                                    Column {
                                        DamagedPairingsCard(
                                            app.knownHostStore,
                                            Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                        )
                                        FloatingRequestBar(
                                            app = app,
                                            visible = true,
                                        )
                                    }
                                },
                            )
                        }

                        StarryLauncherTab.Bots -> {
                            StarryBotsLauncherContent(
                                app = app,
                                botItems = orderedBots,
                                primaryOnlineHost = primaryOnlineHost,
                                topContentPadding = topBarClearance,
                                onNavigate = onNavigate,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                // Floating top bar: 48dp Hamburger | Centered 2-segment [Sessions | Bots] | Overview / +
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .topSafeInsetPadding()
                        .height(PHONE_TOP_BAR_HEIGHT_DP.dp)
                        .padding(horizontal = 10.dp),
                ) {
                    KettuGlassIconButton(
                        icon = KettuIcon.Menu,
                        contentDescription = if (KettuStrings.isChinese()) "打开工作区菜单" else "Open workspace menu",
                        onClick = { scope.launch { drawerState.open() } },
                        iconSize = 18.dp,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )

                    StarryLauncherSegmentPill(
                        selected = activeTab,
                        pageOffset = {
                            (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                        },
                        botsWaitingCount = botsWaitingCount,
                        botsRunningCount = botsRunningCount,
                        onSelect = ::selectTab,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                val enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.88f, animationSpec = tween(160))
                                val exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.88f, animationSpec = tween(100))
                                enter togetherWith exit
                            },
                            label = "starryTopRightAction",
                        ) { tab ->
                            when (tab) {
                                StarryLauncherTab.Sessions -> OverviewGlassActionButton(
                                    app = app,
                                    hosts = hosts,
                                    onClick = { onNavigate(AppRoute.Overview) },
                                )

                                StarryLauncherTab.Bots -> KettuGlassIconButton(
                                    icon = KettuIcon.Plus,
                                    contentDescription = KettuStrings.t("New bot"),
                                    onClick = {
                                        val host = primaryOnlineHost
                                        if (host == null) {
                                            app.showToast(KettuStrings.t("Computer is offline"))
                                        } else {
                                            onNavigate(AppRoute.NewBot(hostId = host.id))
                                        }
                                    },
                                    iconSize = 18.dp,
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

@Composable
private fun StarryLauncherSegmentPill(
    selected: StarryLauncherTab,
    pageOffset: () -> Float,
    botsWaitingCount: Int,
    botsRunningCount: Int,
    onSelect: (StarryLauncherTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Palette.colors
    val shape = CircleShape
    // Measured child bounds inside the inner Row: [sessionsX, sessionsW, botsX, botsW].
    val slots = remember { FloatArray(4) }
    var slotsVersion by remember { mutableIntStateOf(0) }
    val latestSelected by rememberUpdatedState(selected)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val pillBg = if (colors.isDark) Color.White.copy(alpha = 0.14f) else colors.card
    val pillBorder = if (colors.isDark) Color.White.copy(alpha = 0.18f) else colors.line

    fun recordSlot(index: Int, x: Float, width: Float) {
        val base = index * 2
        if (slots[base] != x || slots[base + 1] != width) {
            slots[base] = x
            slots[base + 1] = width
            slotsVersion++
        }
    }

    fun tabAt(x: Float): StarryLauncherTab? {
        val w0 = slots[1]
        val w1 = slots[3]
        if (w0 <= 0f || w1 <= 0f) return null
        val mid = ((slots[0] + w0 * 0.5f) + (slots[2] + w1 * 0.5f)) * 0.5f
        val onFirstHalf = if (slots[0] <= slots[2]) x < mid else x >= mid
        return if (onFirstHalf) StarryLauncherTab.Sessions else StarryLauncherTab.Bots
    }

    Row(
        modifier = modifier
            .kettuGlass(
                shape = shape,
                style = KettuGlassStyle.Surface,
                tint = if (colors.isDark) StarryTokens.DarkGlassPillTint.copy(alpha = 0.58f) else colors.subtle,
                borderColor = if (colors.isDark) Color.Unspecified else colors.line,
                borderWidth = 0.75.dp,
                shadowElevation = if (colors.isDark) 8.dp else 2.dp,
            )
            .padding(3.dp)
            .drawBehind {
                @Suppress("UNUSED_VARIABLE")
                val version = slotsVersion
                val w0 = slots[1]
                val w1 = slots[3]
                if (w0 <= 0f || w1 <= 0f) return@drawBehind
                val fraction = pageOffset().coerceIn(0f, 1f)
                val left = lerp(slots[0], slots[2], fraction)
                val width = lerp(w0, w1, fraction)
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = pillBg,
                    topLeft = Offset(left, 0f),
                    size = Size(width, size.height),
                    cornerRadius = radius,
                )
                if (pillBorder != Color.Transparent) {
                    val strokePx = 0.6.dp.toPx()
                    val half = strokePx / 2f
                    drawRoundRect(
                        color = pillBorder,
                        topLeft = Offset(left + half, half),
                        size = Size(
                            (width - strokePx).coerceAtLeast(0f),
                            (size.height - strokePx).coerceAtLeast(0f),
                        ),
                        cornerRadius = CornerRadius(
                            (size.height - strokePx) / 2f,
                            (size.height - strokePx) / 2f,
                        ),
                        style = Stroke(width = strokePx),
                    )
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val next = tabAt(offset.x)
                        if (next != null && next != latestSelected) latestOnSelect(next)
                    },
                    onHorizontalDrag = { change, _ ->
                        val next = tabAt(change.position.x)
                        if (next != null && next != latestSelected) latestOnSelect(next)
                    },
                )
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        StarrySegmentItem(
            label = if (KettuStrings.isChinese()) "会话" else KettuStrings.t("Sessions"),
            selected = selected == StarryLauncherTab.Sessions,
            dotColor = null,
            onClick = { onSelect(StarryLauncherTab.Sessions) },
            modifier = Modifier.onPlaced { coords ->
                recordSlot(0, coords.positionInParent().x, coords.size.width.toFloat())
            },
        )
        StarrySegmentItem(
            label = KettuStrings.t("Bots"),
            selected = selected == StarryLauncherTab.Bots,
            dotColor = when {
                botsWaitingCount > 0 -> colors.attDot
                botsRunningCount > 0 -> colors.online
                else -> null
            },
            onClick = { onSelect(StarryLauncherTab.Bots) },
            modifier = Modifier.onPlaced { coords ->
                recordSlot(1, coords.positionInParent().x, coords.size.width.toFloat())
            },
        )
    }
}

@Composable
private fun StarrySegmentItem(
    label: String,
    selected: Boolean,
    dotColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Palette.colors
    Row(
        modifier = modifier
            .clip(CircleShape)
            .semantics { this.selected = selected }
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = KettuType.buttonSmall.copy(
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (selected) colors.ink else colors.ink2,
            maxLines = 1,
        )
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StarryBotsLauncherContent(
    app: AppModel,
    botItems: List<ScopedBotItem>,
    primaryOnlineHost: HostModel?,
    topContentPadding: Dp,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Palette.colors
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val hazeState = LocalKettuHazeState.current

    val requestSnapshot by app.requests.state.collectAsState()
    val (globalWaitingEntries, waitingHostStates) = rememberGlobalWaitingEntries(app)
    val botWaitingEntries = remember(globalWaitingEntries, waitingHostStates) {
        filterBotWaitingEntries(globalWaitingEntries, waitingHostStates)
    }

    val waitingBots = remember(botItems) {
        botItems.filter { it.bot.totalWaitingCount > 0 || it.bot.effectiveStatus == BotStatus.NEEDS_YOU }
    }
    val activeBotsCount = remember(botItems) {
        botItems.count { it.bot.activeCount > 0 || it.bot.totalWaitingCount > 0 || it.bot.effectiveStatus == BotStatus.NEEDS_YOU }
    }
    val onlineBotItems = remember(botItems) {
        botItems.filter { it.hostState.effectiveLinkVisual() == HostLinkVisual.Online && !it.bot.paused }
    }

    var selectedBotKey by rememberSaveable { mutableStateOf<String?>(null) }
    val targetBotItem = remember(selectedBotKey, onlineBotItems, botItems) {
        onlineBotItems.firstOrNull { it.stableKey == selectedBotKey }
            ?: onlineBotItems.firstOrNull()
            ?: botItems.firstOrNull()
    }
    var quickDraft by rememberSaveable { mutableStateOf("") }
    var sendingQuick by remember { mutableStateOf(false) }
    var showBotPickerSheet by remember { mutableStateOf(false) }
    var quickDispatchTarget by remember { mutableStateOf<ScopedBotItem?>(null) }
    var bottomTrayHeightPx by remember { mutableIntStateOf(0) }
    val listBottomPadding = with(density) { bottomTrayHeightPx.toDp() } + 16.dp
    val nowMs = remember { System.currentTimeMillis() }

    // Ensure concrete approval details for waiting Bots are fetched for the bottom floating bar & drawer.
    LaunchedEffect(botWaitingEntries.map { it.id }, waitingBots.map { it.stableKey }) {
        if (botWaitingEntries.any { it.request == null } || (waitingBots.isNotEmpty() && botWaitingEntries.isEmpty())) {
            val hosts = app.state.value.hosts
            val targets = app.requests.collectAskTargets(hosts, waitingHostStates, requestSnapshot)
            if (targets.isNotEmpty()) {
                app.requests.rereadSessionAsks(targets)
            }
        }
    }

    fun sendQuickMessage() {
        val target = targetBotItem ?: return
        val text = quickDraft.trim()
        if (text.isEmpty() || sendingQuick) return
        if (target.hostState.effectiveLinkVisual() != HostLinkVisual.Online) {
            app.showToast(KettuStrings.t("Computer is offline"))
            return
        }
        sendingQuick = true
        scope.launch {
            val chatId = target.bot.defaultChat?.id ?: target.bot.defaultChatId ?: "main"
            runCatching {
                target.host.sendOnce.send(
                    place = "launcher",
                    to = target.bot.id,
                    sent = listOf(chatId, text),
                    arrived = { if (quickDraft.trim() == text) quickDraft = "" },
                ) { requestId ->
                    target.host.sendBotChat(
                        botId = target.bot.id,
                        chatId = chatId,
                        text = text,
                        content = listOf(UserContent.Text(text)),
                        requestId = requestId,
                    ).getOrThrow()
                }
            }.onSuccess {
                quickDraft = ""
                sendingQuick = false
                onNavigate(AppRoute.BotChat(target.host.id, target.bot.id, chatId))
            }.onFailure { err ->
                if (err is CancellationException) throw err
                sendingQuick = false
                app.showToast(target.host.sendFailureWords(err) ?: KettuStrings.t("Action failed"))
            }
        }
    }

    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .then(if (hazeState != null) Modifier.kettuHazeSource(hazeState, zIndex = 0f) else Modifier),
            contentPadding = PaddingValues(
                top = topContentPadding + 18.dp,
                bottom = listBottomPadding,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Centered Bots Hero
            item(key = "bots_hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (KettuStrings.isChinese()) "你的 AI 团队" else "Your AI Bots",
                        style = KettuType.proseGreeting.copy(
                            fontSize = 27.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() },
                    )
                    val subtitle = when {
                        botItems.isEmpty() ->
                            if (KettuStrings.isChinese()) "暂无 Bot · 点击右上角 + 创建一个" else "No bots yet · Tap + to create one"
                        activeBotsCount > 0 ->
                            if (KettuStrings.isChinese()) "${botItems.size} 个 Bot · $activeBotsCount 个活跃中" else KettuStrings.tf("%lld bots · %lld active", botItems.size, activeBotsCount)
                        else ->
                            if (KettuStrings.isChinese()) "${botItems.size} 个 Bot 就绪 · 点击进入聚焦对话" else KettuStrings.tf("%lld bots ready", botItems.size)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        waitingBots.isNotEmpty() -> colors.attDot
                                        botItems.isNotEmpty() -> colors.online
                                        else -> colors.faint
                                    },
                                ),
                        )
                        Text(
                            text = subtitle,
                            style = KettuType.facts.copy(fontSize = 13.sp),
                            color = colors.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Inset-grouped Bots list (tapping pushes the Option 2 Bot Focused Launcher)
            if (botItems.isNotEmpty()) {
                item(key = "bots_list_group") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (KettuStrings.isChinese()) "全部 Bots" else KettuStrings.t("Bots"),
                            style = KettuType.section.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                            color = colors.ink2,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        StarryGlassCard(shape = RoundedCornerShape(20.dp)) {
                            botItems.forEachIndexed { idx, item ->
                                val bot = item.bot
                                val online = item.hostState.effectiveLinkVisual() == HostLinkVisual.Online
                                val subtitleText = when {
                                    bot.paused -> KettuStrings.t("Paused")
                                    !online -> KettuStrings.t("Offline")
                                    bot.description.isNotBlank() -> bot.description
                                    else -> "${item.hostState.name} · ${formatShortAgo(item.displayTimestamp, nowMs)}"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onNavigate(AppRoute.BotPage(item.host.id, bot.id))
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    BotAvatarView(
                                        avatar = bot.avatar,
                                        name = bot.name,
                                        size = 40.dp,
                                        botId = bot.id,
                                        host = item.host,
                                        status = bot.effectiveStatus,
                                        showStatusDot = true,
                                        isPrivate = bot.isPrivate,
                                        offline = !online,
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = bot.name,
                                                style = KettuType.rowTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                                                color = colors.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (bot.handle.isNotBlank()) {
                                                Text(
                                                    text = "@${bot.handle}",
                                                    style = KettuType.tag.copy(fontSize = 11.5.sp),
                                                    color = colors.ink3,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                        Text(
                                            text = subtitleText,
                                            style = KettuType.facts.copy(fontSize = 12.5.sp),
                                            color = colors.ink3,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    val botWaitingTotal = maxOf(
                                        bot.totalWaitingCount,
                                        if (bot.effectiveStatus == BotStatus.NEEDS_YOU) 1 else 0,
                                    )
                                    when {
                                        botWaitingTotal > 0 -> {
                                            val firstEntryForBot = botWaitingEntries.firstOrNull { entry ->
                                                val nb = entry.needItem.bot(waitingHostStates)
                                                nb != null && nb.hostId == item.host.id && nb.botId == bot.id
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(colors.attTint)
                                                    .border(0.5.dp, colors.attRing, CircleShape)
                                                    .then(
                                                        if (firstEntryForBot != null) {
                                                            Modifier.clickable {
                                                                app.requests.openSheet(entryId = firstEntryForBot.id)
                                                            }
                                                        } else {
                                                            Modifier
                                                        },
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                AttentionDot(size = 6.dp)
                                                Text(
                                                    text = "$botWaitingTotal",
                                                    style = KettuType.tag.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.att,
                                                )
                                            }
                                        }
                                        bot.activeCount > 0 -> {
                                            Row(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(colors.successTint)
                                                    .border(0.5.dp, colors.successEdge, CircleShape)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.online),
                                                )
                                                Text(
                                                    text = "${bot.activeCount}",
                                                    style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                                                    color = colors.success,
                                                )
                                            }
                                        }
                                    }
                                    KettuIconView(icon = KettuIcon.ChevronRight, size = 14.dp, tint = colors.faint)
                                }
                                if (idx < botItems.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = colors.lineSubtle,
                                        modifier = Modifier.padding(start = 66.dp, end = 14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "bots_empty") {
                    StarryGlassCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            KettuIconView(icon = KettuIcon.Bot, size = 28.dp, tint = colors.ink2)
                            Text(
                                text = if (KettuStrings.isChinese()) "还没有配置 Bot" else "No Bots yet",
                                style = KettuType.rowTitle,
                                color = colors.ink,
                            )
                            Text(
                                text = if (KettuStrings.isChinese()) {
                                    "创建一个专属 Bot，跨电脑异步派活并沉淀共享记忆。"
                                } else {
                                    "Create a dedicated Bot to dispatch async work across paired computers."
                                },
                                style = KettuType.facts,
                                color = colors.ink3,
                                textAlign = TextAlign.Center,
                            )
                            if (primaryOnlineHost != null) {
                                KettuButton(
                                    text = KettuStrings.t("New bot"),
                                    style = KettuButtonStyle.Primary,
                                    onClick = { onNavigate(AppRoute.NewBot(hostId = primaryOnlineHost.id)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom floating @Bot Quick-Dispatch Composer + FloatingRequestBar
        ComposerBottomBackdrop(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .imePadding()
                .onSizeChanged { bottomTrayHeightPx = it.height },
            fadeHeight = 16.dp,
            surfaceColor = colors.app,
            applyBottomInsets = true,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                FloatingRequestBar(app = app, visible = true)
            }

            if (targetBotItem != null) {
                val canSendQuick = quickDraft.isNotBlank() &&
                    !sendingQuick &&
                    targetBotItem.hostState.effectiveLinkVisual() == HostLinkVisual.Online &&
                    !targetBotItem.bot.paused
                KettuGlassComposerTray(
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                                .heightIn(min = 34.dp, max = 110.dp),
                        ) {
                            if (quickDraft.isEmpty()) {
                                Text(
                                    text = if (KettuStrings.isChinese()) {
                                        "向 @${targetBotItem.bot.name} 快速发一句或派活…"
                                    } else {
                                        "Message @${targetBotItem.bot.name}…"
                                    },
                                    style = KettuType.body,
                                    color = colors.faint,
                                )
                            }
                            BasicTextField(
                                value = quickDraft,
                                onValueChange = { quickDraft = it },
                                textStyle = KettuType.body.copy(color = colors.ink),
                                cursorBrush = SolidColor(colors.control),
                                maxLines = 4,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = { if (canSendQuick) sendQuickMessage() },
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            // Select target Bot pill
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.subtle)
                                    .border(0.5.dp, colors.line, CircleShape)
                                    .clickable { showBotPickerSheet = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                BotAvatarView(
                                    avatar = targetBotItem.bot.avatar,
                                    name = targetBotItem.bot.name,
                                    size = 18.dp,
                                    botId = targetBotItem.bot.id,
                                    host = targetBotItem.host,
                                )
                                Text(
                                    text = "@${targetBotItem.bot.name}",
                                    style = KettuType.buttonSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 126.dp),
                                )
                                KettuIconView(icon = KettuIcon.ChevronDown, size = 11.dp, tint = colors.ink3)
                            }

                            // Cross-host structured dispatch shortcut
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { quickDispatchTarget = targetBotItem }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                KettuIconView(icon = KettuIcon.Bolt, size = 13.dp, tint = colors.ink3)
                                Text(
                                    text = if (KettuStrings.isChinese()) "跨机派活" else KettuStrings.t("Quick dispatch"),
                                    style = KettuType.tag.copy(fontWeight = FontWeight.Medium),
                                    color = colors.ink2,
                                )
                            }

                            Spacer(Modifier.weight(1f))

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
                                        enabled = canSendQuick,
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sendQuickMessage()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (sendingQuick) {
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
                                        face = if (canSendQuick) SendFace.Send else SendFace.Idle,
                                        modifier = Modifier.kettuPressScale(
                                            pressedScale = 0.90f,
                                            enabled = canSendQuick,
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

    if (showBotPickerSheet && botItems.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showBotPickerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.app,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (KettuStrings.isChinese()) "选择要对话的 Bot" else "Choose a Bot",
                    style = KettuType.navTitle,
                    color = colors.ink,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
                botItems.forEach { item ->
                    val chosen = item.stableKey == targetBotItem?.stableKey
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (chosen) colors.subtle else Color.Transparent)
                            .clickable {
                                selectedBotKey = item.stableKey
                                showBotPickerSheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BotAvatarView(
                            avatar = item.bot.avatar,
                            name = item.bot.name,
                            size = 34.dp,
                            botId = item.bot.id,
                            host = item.host,
                            status = item.bot.effectiveStatus,
                            showStatusDot = true,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.bot.name,
                                style = KettuType.rowTitle.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.hostState.name,
                                style = KettuType.tag,
                                color = colors.ink3,
                                maxLines = 1,
                            )
                        }
                        if (chosen) {
                            KettuIconView(icon = KettuIcon.Check, size = 16.dp, tint = colors.control)
                        }
                    }
                }
            }
        }
    }

    quickDispatchTarget?.let { target ->
        BotQuickDispatchSheet(
            app = app,
            host = target.host,
            bot = target.bot,
            onDispatched = { req ->
                quickDispatchTarget = null
                onNavigate(AppRoute.BotTaskDetail(target.host.id, target.bot.id, req.id))
            },
            onDismiss = { quickDispatchTarget = null },
        )
    }
}

@Composable
private fun StarryWorkspaceDrawerSheet(
    hostPairs: List<Pair<HostModel, HostUiState>>,
    profile: AccountProfile?,
    hostFilter: String?,
    canToggleAppearance: Boolean,
    onToggleAppearance: () -> Unit,
    onNavigateAndClose: (AppRoute) -> Unit,
    onSwitchToClassicHome: () -> Unit,
    onCloseDrawer: () -> Unit,
) {
    val colors = Palette.colors
    ModalDrawerSheet(
        modifier = Modifier
            .widthIn(min = 276.dp, max = 312.dp)
            .fillMaxHeight(),
        drawerContainerColor = if (colors.isDark) Color(0xFF0A0E17) else colors.app,
        drawerContentColor = colors.ink,
        drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .topSafeInsetPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Search trigger capsule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.card)
                    .border(0.75.dp, colors.line, RoundedCornerShape(14.dp))
                    .clickable { onNavigateAndClose(AppRoute.Search) }
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KettuIconView(icon = KettuIcon.Search, size = 16.dp, tint = colors.ink3)
                Text(
                    text = KettuStrings.t("Search"),
                    style = KettuType.body.copy(fontSize = 14.5.sp),
                    color = colors.ink3,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DrawerNavItem(
                    icon = KettuIcon.Sparkles,
                    title = if (KettuStrings.isChinese()) "星空启动台" else "Starry Launcher",
                    selected = true,
                    onClick = onCloseDrawer,
                )
                DrawerNavItem(
                    icon = KettuIcon.Folder,
                    title = if (KettuStrings.isChinese()) "全部项目与会话树" else KettuStrings.t("Projects"),
                    onClick = { onNavigateAndClose(AppRoute.ProjectsTree) },
                )
                DrawerNavItem(
                    icon = KettuIcon.Artifacts,
                    title = KettuStrings.t("Artifacts"),
                    onClick = { onNavigateAndClose(AppRoute.ArtifactsList) },
                )
                DrawerNavItem(
                    icon = KettuIcon.Routines,
                    title = KettuStrings.t("Routines"),
                    onClick = { onNavigateAndClose(AppRoute.Routines(hostFilter)) },
                )
                DrawerNavItem(
                    icon = KettuIcon.Usage,
                    title = KettuStrings.t("Usage"),
                    onClick = { onNavigateAndClose(AppRoute.Usage(hostFilter)) },
                )

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = colors.lineSubtle,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                )

                Text(
                    text = if (KettuStrings.isChinese()) "低频工具" else "More tools",
                    style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink3,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                )
                DrawerNavItem(
                    icon = KettuIcon.Workflow,
                    title = if (KettuStrings.isChinese()) "工作流" else KettuStrings.t("Workflow"),
                    onClick = {
                        onNavigateAndClose(
                            AppRoute.NewSession(
                                NewSessionTarget(hostId = hostFilter, initialWorkflow = true),
                            ),
                        )
                    },
                )
                if (canToggleAppearance) {
                    DrawerNavItem(
                        icon = if (colors.isDark) KettuIcon.Sun else KettuIcon.Moon,
                        title = if (colors.isDark) {
                            if (KettuStrings.isChinese()) "切到原生浅色背景" else "Switch to native light"
                        } else {
                            if (KettuStrings.isChinese()) "切回深色星空背景" else "Switch to dark starry"
                        },
                        onClick = onToggleAppearance,
                    )
                }
                DrawerNavItem(
                    icon = KettuIcon.Layers,
                    title = if (KettuStrings.isChinese()) "切回经典项目树首页" else "Switch to Classic Home",
                    onClick = onSwitchToClassicHome,
                )

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = colors.lineSubtle,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (KettuStrings.isChinese()) "已配对电脑" else KettuStrings.t("Computers"),
                        style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink3,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "+ ${if (KettuStrings.isChinese()) "添加" else KettuStrings.t("Add")}",
                        style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                        color = if (colors.isDark) StarryTokens.WarmGoldRim else colors.control,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onNavigateAndClose(AppRoute.AddComputer) }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }

                hostPairs.forEach { (host, st) ->
                    val online = st.effectiveLinkVisual() == HostLinkVisual.Online
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onNavigateAndClose(AppRoute.Host(host.id)) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (online) colors.online else colors.faint),
                        )
                        HostSystemIcon(system = st.platform, size = 14.dp, tint = colors.ink2)
                        Text(
                            text = st.name,
                            style = KettuType.facts.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Bottom Account & Settings entry with subtle warm hairline rim
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.card)
                    .border(
                        width = 0.75.dp,
                        brush = if (colors.isDark) StarryTokens.WarmCardRimBrush else SolidColor(colors.line),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .clickable { onNavigateAndClose(AppRoute.You) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AccountAvatar(
                    name = profile?.displayName,
                    avatarUrl = profile?.avatarUrl,
                    size = 34.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile?.displayName?.takeIf { it.isNotBlank() } ?: KettuStrings.t("Account"),
                        style = KettuType.rowTitle.copy(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold),
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (KettuStrings.isChinese()) "我的账号与设置" else KettuStrings.t("Settings"),
                        style = KettuType.tag,
                        color = colors.ink3,
                        maxLines = 1,
                    )
                }
                KettuIconView(icon = KettuIcon.Settings, size = 16.dp, tint = colors.ink3)
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    icon: KettuIcon,
    title: String,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = Palette.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) colors.subtle else Color.Transparent)
            .then(
                if (selected) Modifier.border(0.6.dp, colors.line, shape) else Modifier,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        KettuIconView(
            icon = icon,
            size = 17.dp,
            tint = if (selected) {
                if (colors.isDark) StarryTokens.WarmGoldRim else colors.control
            } else {
                colors.ink2
            },
        )
        Text(
            text = title,
            style = KettuType.rowTitle.copy(
                fontSize = 14.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (selected) colors.ink else colors.ink2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
