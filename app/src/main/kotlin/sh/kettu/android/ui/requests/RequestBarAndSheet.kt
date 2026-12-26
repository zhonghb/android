package sh.kettu.android.ui.requests

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import sh.kettu.android.app.AppModel
import sh.kettu.android.app.AskTarget
import sh.kettu.android.app.AppRoute
import sh.kettu.android.app.HostModel
import sh.kettu.android.app.HostUiState
import sh.kettu.android.app.KettuStrings
import sh.kettu.android.app.NeedBot
import sh.kettu.android.app.NeedItem
import sh.kettu.android.app.RequestStore
import sh.kettu.android.app.SessionAnswers
import sh.kettu.android.app.WaitingRequestEntry
import sh.kettu.android.theme.AgentMark
import sh.kettu.android.theme.HostSystemIcon
import sh.kettu.android.theme.KettuIcon
import sh.kettu.android.theme.KettuIconView
import sh.kettu.android.theme.KettuType
import sh.kettu.android.theme.Palette
import sh.kettu.android.theme.tabular
import sh.kettu.android.ui.bots.BotApprovalKindPill
import sh.kettu.android.ui.bots.BotApprovalReplyAction
import sh.kettu.android.ui.bots.BotAvatarView
import sh.kettu.android.ui.bots.BotWorkApprovalRoute
import sh.kettu.android.ui.bots.DrawerCircleIconBtn
import sh.kettu.android.ui.bots.botApprovalKindBadge
import sh.kettu.android.ui.bots.botApprovalPreview
import sh.kettu.android.ui.bots.findBotWorkRequest
import sh.kettu.android.ui.bots.isBotWorkHostRestricted
import sh.kettu.android.ui.bots.resolveBotApprovalReplyAction
import sh.kettu.android.ui.bots.resolveBotWorkApprovalRoute
import sh.kettu.android.ui.bots.resolveBotWorkMainAnswerSession
import sh.kettu.android.ui.bots.sendCustomReplyMessage
import sh.kettu.android.ui.common.AnnounceItemByItself
import sh.kettu.android.ui.common.AnswerPause
import sh.kettu.android.ui.common.AnswerPauseScope
import sh.kettu.android.ui.common.AnswerRow
import sh.kettu.android.ui.common.AnswerableItem
import sh.kettu.android.ui.common.AttentionDot
import sh.kettu.android.ui.common.DotMatrix
import sh.kettu.android.ui.common.HostLinkVisual
import sh.kettu.android.ui.common.KettuButton
import sh.kettu.android.ui.common.KettuButtonStyle
import sh.kettu.android.ui.common.KettuGlassStyle
import sh.kettu.android.ui.common.KettuMarkdown
import sh.kettu.android.ui.common.ModalBottomSheet
import sh.kettu.android.ui.common.ProjectIconMark
import sh.kettu.android.ui.common.SegmentStepState
import sh.kettu.android.ui.common.StarryTokens
import sh.kettu.android.ui.common.WorkflowSegmentedRing
import sh.kettu.android.ui.common.dropsPausedTaps
import sh.kettu.android.ui.common.entersByItself
import sh.kettu.android.ui.common.kettuGlass
import sh.kettu.android.ui.common.kettuPressScale
import sh.kettu.android.ui.common.view
import sh.kettu.android.ui.common.warmFocusRim
import sh.kettu.android.ui.hosts.HostBanner
import sh.kettu.android.ui.tasks.taskNeedKey
import sh.kettu.kit.client.retryStep
import sh.kettu.kit.client.reviewRound
import sh.kettu.kit.model.SessionOrigin
import sh.kettu.kit.model.StepState
import sh.kettu.kit.model.TaskNeed
import sh.kettu.kit.model.TaskSummary
import sh.kettu.kit.model.TaskView
import sh.kettu.kit.model.ThreadRequest
import kotlin.math.absoluteValue
import sh.kettu.kit.model.formatWorkflowQuestionPreview
import kotlin.math.max

/**
 * Observes all paired hosts while the app is active, keeping global [RequestStore] routine lists,
 * pending session requests, and waiting workflow task views fresh.
 */
@Composable
internal fun RequestStoreObserver(
    app: AppModel,
    isMainPhase: Boolean,
    readingRequests: Boolean,
    overviewShown: Boolean = false,
) {
    val appState by app.state.collectAsState()
    val requestSnapshot by app.requests.state.collectAsState()
    val effectiveReadingRequests = readingRequests || (isMainPhase && requestSnapshot.sheetOpen)
    val hosts = appState.hosts
    val hostStates = hosts.associate { it.id to it.state.collectAsState().value }

    val onlineKey = hosts.joinToString(",") { "${it.id}:${hostStates[it.id]?.linkVisual}" }
    LaunchedEffect(onlineKey) {
        app.requests.syncRoutineHosts(hosts)
    }

    WaitingRequestReads(
        requests = app.requests,
        hosts = hosts,
        hostStates = hostStates,
        reading = effectiveReadingRequests,
        overviewShown = isMainPhase && overviewShown,
        sheetShown = isMainPhase && requestSnapshot.sheetOpen,
    )
}

/**
 * Reads what each waiting session and task asks for while [reading], when it changes and when its
 * computer comes online. After a cold start the items come from the cache before any connection.
 * Overview and "Needs you" have it all read again as they come up.
 */
@Composable
internal fun WaitingRequestReads(
    requests: RequestStore,
    hosts: List<HostModel>,
    hostStates: Map<String, HostUiState>,
    reading: Boolean,
    overviewShown: Boolean = false,
    sheetShown: Boolean = false,
) {
    val requestSnapshot by requests.state.collectAsState()
    val askTargets = remember(reading, hosts, hostStates, requestSnapshot.routinesByHost) {
        if (reading) requests.collectAskTargets(hosts, hostStates, requestSnapshot) else emptyList()
    }
    val taskTargets = remember(reading, hosts, hostStates) {
        if (reading) requests.collectTaskTargets(hosts, hostStates) else emptyList()
    }

    LaunchedEffect(overviewShown) {
        if (overviewShown) requests.rereadSessionAsks(askTargets)
    }
    LaunchedEffect(sheetShown) {
        if (sheetShown) requests.rereadSessionAsks(askTargets)
    }
    LaunchedEffect(reading, waitingReadKey(askTargets, hostStates)) {
        requests.refreshSessionAsks(askTargets)
    }
    LaunchedEffect(reading, waitingReadKey(taskTargets.map { (host, id, stamp) -> AskTarget(host, id, stamp) }, hostStates)) {
        requests.refreshTaskViews(taskTargets)
    }
}

/** Changes when a target on an online computer changes, and when a computer with targets comes online. */
private fun waitingReadKey(
    targets: List<AskTarget>,
    hostStates: Map<String, HostUiState>,
): String = targets.mapNotNull { (host, id, stamp, waiting) ->
    hostStates[host.id]?.onlineEpoch?.let { epoch -> "${host.id}#$epoch/$id@$stamp*$waiting" }
}.joinToString("|")

/** Collects the global live [NeedItem] list across every paired host (ignoring hostFilter). */
@Composable
internal fun rememberGlobalNeedItems(app: AppModel): Pair<List<NeedItem>, Map<String, HostUiState>> {
    val appState by app.state.collectAsState()
    val requestSnapshot by app.requests.state.collectAsState()
    val hosts = appState.hosts
    val hostStates = hosts.associate { it.id to it.state.collectAsState().value }
    val answersByHost = hosts.associate { it.id to it.answers.state.collectAsState().value }
    val items = remember(hosts, hostStates, answersByHost, requestSnapshot) {
        app.requests.collectItems(
            hosts = hosts,
            hostStates = hostStates,
            answersByHost = answersByHost,
            snapshot = requestSnapshot,
        )
    }
    return items to hostStates
}

/** Collects the global live [WaitingRequestEntry] list across every paired host (ignoring hostFilter). */
@Composable
internal fun rememberGlobalWaitingEntries(app: AppModel): Pair<List<WaitingRequestEntry>, Map<String, HostUiState>> {
    val appState by app.state.collectAsState()
    val requestSnapshot by app.requests.state.collectAsState()
    val hosts = appState.hosts
    val hostStates = hosts.associate { it.id to it.state.collectAsState().value }
    val answersByHost = hosts.associate { it.id to it.answers.state.collectAsState().value }
    val entries = remember(hosts, hostStates, answersByHost, requestSnapshot) {
        app.requests.collectEntries(
            hosts = hosts,
            hostStates = hostStates,
            answersByHost = answersByHost,
            snapshot = requestSnapshot,
        )
    }
    return entries to hostStates
}

/** The entry as a page that can answer it sees it, naming a task's current step after a tab. */
internal fun WaitingRequestEntry.answerable(
    id: String = this.id,
    snapshot: RequestStore.Snapshot? = null,
): AnswerableItem {
    val taskKind = needItem.kind as? NeedItem.Kind.Task
    val needKey = if (taskKind != null && snapshot != null) {
        needItem.taskNeed(snapshot.taskViewFor(host.id, taskKind.task.id))?.let(::taskNeedKey)
    } else {
        null
    }
    val itemId = if (taskKind != null && snapshot != null) "$id\t${needKey.orEmpty()}" else id
    val waitingOnTaskView = taskKind != null && snapshot != null && needKey == null
    return AnswerableItem(
        id = itemId,
        group = needItem.id,
        loading = isPlaceholder || waitingOnTaskView,
        answeredHere = ::answeredHere,
    )
}

/** Orders sheet entries according to an optional Inbox order, dropping any entries no longer waiting. */
internal fun orderSheetEntries(
    allEntries: List<WaitingRequestEntry>,
    orderedIds: List<String>?,
): List<WaitingRequestEntry> {
    if (orderedIds == null) return allEntries
    val byId = allEntries.associateBy { it.id }
    return orderedIds.mapNotNull { byId[it] }
}

/**
 * Floating fox-orange-ringed translucent bar mounted directly above the bottom tab bar on every
 * tab root whenever >=1 waiting request awaits input across any paired computer.
 */
@Composable
internal fun FloatingRequestBar(
    app: AppModel,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val appState by app.state.collectAsState()
    val requestSnapshot by app.requests.state.collectAsState()
    val (entries, hostStates) = rememberGlobalWaitingEntries(app)
    val shouldShow = visible && entries.isNotEmpty()
    val density = LocalDensity.current

    DisposableEffect(shouldShow) {
        if (!shouldShow) {
            app.requests.setBarHeightDp(0f)
        }
        onDispose {
            app.requests.setBarHeightDp(0f)
        }
    }

    AnimatedVisibility(
        visible = shouldShow,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        modifier = modifier,
    ) {
        if (entries.isNotEmpty()) {
            RequestBarPill(
                entries = entries,
                hostStates = hostStates,
                activeHostFilter = appState.hostFilter,
                snapshot = requestSnapshot,
                onClick = { app.requests.openSheet() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .onSizeChanged { size ->
                        val dp = with(density) { size.height.toDp().value }
                        app.requests.setBarHeightDp(dp + 8f)
                    },
            )
        }
    }
}

@Composable
private fun RequestBarPill(
    entries: List<WaitingRequestEntry>,
    hostStates: Map<String, HostUiState>,
    activeHostFilter: String?,
    snapshot: RequestStore.Snapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Palette.colors
    val shape = RoundedCornerShape(30.dp)
    val single = entries.singleOrNull()
    val lead = entries.first()
    val sameBotName = remember(entries, hostStates) {
        val names = entries.map { it.needItem.bot(hostStates)?.let { b -> "${b.hostId}/${b.botId}" to b.name } }.distinct()
        if (names.size == 1) names.first()?.second else null
    }
    val leadPreview = remember(lead, snapshot) { botApprovalPreview(lead, snapshot) }

    Box(
        modifier = modifier
            .kettuPressScale(pressedScale = 0.97f)
            .kettuGlass(
                shape = shape,
                style = KettuGlassStyle.Tray,
                borderColor = colors.attRing,
                borderWidth = 1.dp,
            )
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (single != null || sameBotName != null) {
                Box {
                    NeedItemMark(item = lead.needItem, bot = lead.needItem.bot(hostStates), size = 30.dp)
                    AttentionDot(
                        size = 9.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 3.dp, y = (-3).dp),
                    )
                }
            } else {
                // Up to 3 overlapping source marks (deduplicated by source session/task/bot).
                val shown = entries.distinctBy { entry ->
                    entry.needItem.bot(hostStates)?.let { "${it.hostId}/${it.botId}" } ?: entry.needItem.id
                }.take(3)
                Box(modifier = Modifier.width((30 + (shown.size - 1) * 18).dp)) {
                    shown.forEachIndexed { idx, entry ->
                        Box(
                            modifier = Modifier
                                .offset(x = (idx * 18).dp)
                                .border(1.5.dp, colors.card, CircleShape)
                                .clip(CircleShape),
                        ) {
                            NeedItemMark(item = entry.needItem, bot = entry.needItem.bot(hostStates), size = 28.dp)
                        }
                    }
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
                        text = when {
                            single != null -> single.needItem.name(hostStates)
                            sameBotName != null -> sameBotName
                            else -> KettuStrings.tf("%d need you", entries.size)
                        },
                        style = KettuType.rowTitle.copy(fontSize = 15.sp),
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (entries.size > 1 && sameBotName != null) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.attTint)
                                .border(0.5.dp, colors.attRing, CircleShape)
                                .padding(horizontal = 7.dp, vertical = 1.5.dp),
                        ) {
                            Text(
                                text = KettuStrings.tf("%lld waiting", entries.size.toLong()),
                                style = KettuType.tag.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold).tabular,
                                color = colors.att,
                                maxLines = 1,
                            )
                        }
                    }
                }

                val otherHost = activeHostFilter != null && activeHostFilter != lead.host.id
                val previewLine = if (single != null || sameBotName != null) {
                    leadPreview.text
                } else if (lead.request != null) {
                    "${lead.needItem.name(hostStates)} · ${leadPreview.text}"
                } else {
                    entries.map { it.needItem.name(hostStates) }.distinct().joinToString(" · ")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (otherHost && single != null) {
                        HostSystemIcon(
                            system = single.hostState.platform,
                            size = 11.dp,
                            tint = colors.ink2,
                        )
                        Text(
                            text = "${single.hostState.name} · $previewLine",
                            style = KettuType.facts.copy(fontSize = 13.5.sp),
                            color = colors.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        KettuIconView(
                            icon = waitingEntryIcon(lead, snapshot),
                            size = 14.dp,
                            tint = colors.attDot,
                        )
                        Text(
                            text = previewLine,
                            style = if (leadPreview.monospace && (single != null || sameBotName != null)) {
                                KettuType.code.copy(fontSize = 12.5.sp)
                            } else {
                                KettuType.facts.copy(fontSize = 13.5.sp)
                            },
                            color = colors.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            KettuIconView(
                icon = KettuIcon.ChevronUp,
                size = 15.dp,
                tint = colors.ink3,
            )
        }
    }
}

/**
 * Swipeable modal bottom sheet answering EVERY pending request across all paired computers
 * in-place, auto-advancing on answer and auto-closing when the queue becomes empty.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RequestSheetHost(
    app: AppModel,
    canStayOpen: Boolean,
    onNavigate: (AppRoute) -> Unit,
) {
    val requestSnapshot by app.requests.state.collectAsState()
    val appState by app.state.collectAsState()
    val (allEntries, hostStates) = rememberGlobalWaitingEntries(app)
    val entries = remember(allEntries, requestSnapshot.sheetOrderIds) {
        orderSheetEntries(allEntries, requestSnapshot.sheetOrderIds)
    }

    LaunchedEffect(canStayOpen) {
        if (!canStayOpen && requestSnapshot.sheetOpen) {
            app.requests.closeSheet()
        }
    }
    LaunchedEffect(entries.isEmpty(), requestSnapshot.sheetOpen) {
        if (requestSnapshot.sheetOpen && entries.isEmpty()) {
            app.requests.closeSheet()
        }
    }

    if (!requestSnapshot.sheetOpen || entries.isEmpty()) return

    val colors = Palette.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    key(requestSnapshot.sheetOpenNonce) {
        val initialEntryIds = entries.map { it.id }
        val initialIndex = requestSnapshot.sheetTargetEntryId
            ?.let { target -> initialEntryIds.indexOf(target).takeIf { it >= 0 } }
            ?: 0

        var shownId by remember { mutableStateOf<String?>(initialEntryIds.getOrNull(initialIndex)) }
        var place by remember { mutableIntStateOf(initialIndex) }

        val entryIds = entries.map { it.id }
        val resolvedIndex = entryIds.indexOf(shownId).takeIf { it >= 0 }
            ?: place.coerceIn(0, max(0, entries.lastIndex))

        val pagerState = rememberPagerState(
            initialPage = resolvedIndex,
            pageCount = { entries.size },
        )
        val railState = rememberLazyListState()
        var replyOpenEntryId by remember { mutableStateOf<String?>(null) }
        val replyDrafts = remember { mutableStateMapOf<String, String>() }

        // Keep pager synchronized when entries arrive or disappear after being answered.
        LaunchedEffect(entryIds) {
            if (entryIds.isEmpty()) {
                app.requests.closeSheet()
                return@LaunchedEffect
            }
            val currentIdx = entryIds.indexOf(shownId)
            val nextIdx = if (currentIdx >= 0) currentIdx else place.coerceIn(0, entryIds.lastIndex)
            shownId = entryIds[nextIdx]
            place = nextIdx
            if (replyOpenEntryId != null && replyOpenEntryId !in entryIds) {
                replyOpenEntryId = null
            }
            if (pagerState.currentPage != nextIdx) {
                pagerState.animateScrollToPage(nextIdx)
            }
        }

        // Update tracked shownId/place when the user swipes horizontally between requests.
        LaunchedEffect(pagerState.currentPage, entryIds) {
            val page = pagerState.currentPage
            if (page in entryIds.indices) {
                val nextId = entryIds[page]
                if (shownId != nextId) {
                    replyOpenEntryId = null
                }
                shownId = nextId
                place = page
                if (entries.size > 1) {
                    railState.animateScrollToItem(page)
                }
            }
        }

        // When the list changes the pager finds the shown entry again only once it is laid out.
        val pause = remember { AnswerPause() }
        var pagedIds by remember { mutableStateOf(entryIds) }
        val shownEntry = entries.firstOrNull { it.id == shownId }.takeIf { pagedIds != entryIds }
            ?: entries[pagerState.currentPage.coerceIn(0, entries.lastIndex)]
        SideEffect { pagedIds = entryIds }
        pause.show(
            item = shownEntry.answerable(snapshot = requestSnapshot),
            waiting = entries.map { it.answerable(snapshot = requestSnapshot).id },
        )
        val pauseView = pause.view()
        AnnounceItemByItself(pauseView, waitingEntrySummaryLine(shownEntry, requestSnapshot))

        val isZh = KettuStrings.isChinese()
        val currentPage = pagerState.currentPage.coerceIn(0, entries.lastIndex)
        val activeEntry = entries[currentPage]
        val activeBot = activeEntry.needItem.bot(hostStates)

        ModalBottomSheet(
            onDismissRequest = { app.requests.closeSheet() },
            sheetState = sheetState,
            containerColor = colors.app,
            dragHandle = null,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp),
            ) {
                // Drag handle pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(colors.lineStrong),
                    )
                }

                // Drawer header: ● 待你审批  1 / N   < > ×
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AttentionDot(size = 8.dp)
                    Text(
                        text = if (isZh) "待你审批" else KettuStrings.t("Needs you"),
                        style = KettuType.navTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                        color = colors.ink,
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.attTint)
                            .border(0.6.dp, colors.attRing, CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "${currentPage + 1} / ${entries.size}",
                            style = KettuType.tag.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold).tabular,
                            color = colors.att,
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (entries.size > 1) {
                        DrawerCircleIconBtn(
                            icon = KettuIcon.ChevronLeft,
                            contentDescription = KettuStrings.t("Previous"),
                            enabled = currentPage > 0,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { pagerState.animateScrollToPage((currentPage - 1).coerceAtLeast(0)) }
                            },
                        )
                        DrawerCircleIconBtn(
                            icon = KettuIcon.ChevronRight,
                            contentDescription = KettuStrings.t("Next"),
                            enabled = currentPage < entries.lastIndex,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { pagerState.animateScrollToPage((currentPage + 1).coerceAtMost(entries.lastIndex)) }
                            },
                        )
                    }
                    DrawerCircleIconBtn(
                        icon = KettuIcon.Close,
                        contentDescription = KettuStrings.t("Close"),
                        enabled = true,
                        onClick = { app.requests.closeSheet() },
                    )
                }

                // Quick card index rail when multiple pending cards exist
                if (entries.size > 1) {
                    LazyRow(
                        state = railState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                    ) {
                        itemsIndexed(entries, key = { _, e -> e.id }) { idx, entry ->
                            val selected = idx == currentPage
                            val nb = entry.needItem.bot(hostStates)
                            val badge = botApprovalKindBadge(entry.request, isZh)
                            val shortLabel = buildString {
                                val name = nb?.name ?: entry.needItem.name(hostStates)
                                append(name.take(10))
                                append(" · ")
                                append(badge.shortTabSuffix)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) colors.attTint else colors.subtle)
                                    .border(
                                        width = if (selected) 0.85.dp else 0.6.dp,
                                        color = if (selected) colors.attRing else colors.lineSubtle,
                                        shape = CircleShape,
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                    }
                                    .padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                NeedItemMark(item = entry.needItem, bot = nb, size = 18.dp)
                                Text(
                                    text = shortLabel,
                                    style = KettuType.tag.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    color = if (selected) colors.ink else colors.ink3,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Peek HorizontalPager: adjacent cards peek cleanly from left & right like a drawer deck
                HorizontalPager(
                    state = pagerState,
                    key = { page -> entries.getOrNull(page)?.id ?: page },
                    contentPadding = PaddingValues(horizontal = if (entries.size > 1) 20.dp else 14.dp),
                    pageSpacing = 10.dp,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    val entry = entries.getOrNull(page) ?: return@HorizontalPager
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                    val cardScale = lerp(0.94f, 1f, (1f - pageOffset.coerceIn(0f, 1f)))
                    val cardAlpha = lerp(0.56f, 1f, (1f - pageOffset.coerceIn(0f, 1f)))
                    val isCurrentPage = page == currentPage

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = cardScale
                                scaleY = cardScale
                                alpha = cardAlpha
                            }
                            .then(
                                if (!isCurrentPage) {
                                    Modifier.clickable {
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        AnswerPauseScope(pauseView) {
                            RequestSheetPage(
                                app = app,
                                entry = entry,
                                hostStates = hostStates,
                                activeHostFilter = appState.hostFilter,
                                snapshot = requestSnapshot,
                                isCurrent = isCurrentPage,
                                replyMode = replyOpenEntryId == entry.id,
                                replyDraft = replyDrafts[entry.id].orEmpty(),
                                onReplyDraftChange = { replyDrafts[entry.id] = it },
                                onToggleReplyMode = { open ->
                                    replyOpenEntryId = if (open) entry.id else null
                                },
                                onOpen = {
                                    app.requests.closeSheet()
                                    val taskView = (entry.needItem.kind as? NeedItem.Kind.Task)?.let {
                                        requestSnapshot.taskViewFor(entry.host.id, it.task.id)
                                    }
                                    onNavigate(entry.needItem.openRoute(hostStates, taskView))
                                },
                                onOpenRoutine = { routineId ->
                                    app.requests.closeSheet()
                                    onNavigate(AppRoute.RoutineDetail(entry.host.id, routineId))
                                },
                                onRefreshEntry = {
                                    val sid = entry.sessionId
                                    if (sid != null) {
                                        app.requests.rereadSessionAsks(listOf(AskTarget(entry.host, sid, entry.askedAt)))
                                    }
                                    entry.host.scheduleRefresh()
                                },
                                onAnswered = {
                                    replyOpenEntryId = null
                                    replyDrafts.remove(entry.id)
                                    entry.sessionId?.let { app.requests.invalidateSession(entry.host.id, it) }
                                    entry.host.scheduleRefresh()
                                },
                            )
                        }
                    }
                }

                // Drawer footer: pagination dots + swipe hint + open conversation shortcut
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (entries.size > 1) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                entries.indices.take(8).forEach { idx ->
                                    val active = idx == currentPage
                                    Box(
                                        modifier = Modifier
                                            .width(if (active) 16.dp else 6.dp)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(if (active) colors.attDot else colors.lineStrong)
                                            .clickable {
                                                scope.launch { pagerState.animateScrollToPage(idx) }
                                            },
                                    )
                                }
                            }
                            Text(
                                text = if (isZh) "左右滑切卡" else "Swipe cards",
                                style = KettuType.tag,
                                color = colors.ink3,
                            )
                        } else {
                            Text(
                                text = if (isZh) "共 1 项待批" else "1 item waiting",
                                style = KettuType.tag,
                                color = colors.ink3,
                            )
                        }
                    }

                    val footerText = when (activeEntry.needItem.kind) {
                        is NeedItem.Kind.Session -> if (activeBot != null) {
                            if (isZh) "进入 ${activeBot.name} 对话" else KettuStrings.tf("Open %@", activeBot.name)
                        } else {
                            KettuStrings.t("Open session")
                        }
                        is NeedItem.Kind.BotMain -> if (isZh) {
                            "进入 ${activeEntry.needItem.kind.bot.name} 对话"
                        } else {
                            KettuStrings.tf("Open %@", activeEntry.needItem.kind.bot.name)
                        }
                        is NeedItem.Kind.Run -> KettuStrings.t("Open run")
                        is NeedItem.Kind.Task -> KettuStrings.t("Open task")
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                app.requests.closeSheet()
                                val taskView = (activeEntry.needItem.kind as? NeedItem.Kind.Task)?.let {
                                    requestSnapshot.taskViewFor(activeEntry.host.id, it.task.id)
                                }
                                onNavigate(activeEntry.needItem.openRoute(hostStates, taskView))
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = footerText,
                            style = KettuType.tag.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                            color = colors.primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        KettuIconView(icon = KettuIcon.External, size = 12.dp, tint = colors.primaryInk)
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestSheetPage(
    app: AppModel,
    entry: WaitingRequestEntry,
    hostStates: Map<String, HostUiState>,
    activeHostFilter: String?,
    snapshot: RequestStore.Snapshot,
    isCurrent: Boolean,
    replyMode: Boolean,
    replyDraft: String,
    onReplyDraftChange: (String) -> Unit,
    onToggleReplyMode: (Boolean) -> Unit,
    onOpen: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onRefreshEntry: () -> Unit,
    onAnswered: () -> Unit,
) {
    val item = entry.needItem
    val colors = Palette.colors
    val isZh = KettuStrings.isChinese()
    val scope = rememberCoroutineScope()
    val hostAnswers by item.host.answers.state.collectAsState()
    val sessionAnswers = item.sessionId?.let { hostAnswers[it] } ?: SessionAnswers()
    val bot = item.bot(hostStates)
    val connected = item.hostState.linkVisual == HostLinkVisual.Online
    val elsewhere = activeHostFilter != null && activeHostFilter != item.host.id
    val explicitRequest = entry.request
    val explicitSuggestion = entry.suggestion
    val badge = remember(explicitRequest, isZh) { botApprovalKindBadge(explicitRequest, isZh) }
    val preview = remember(entry, snapshot) { botApprovalPreview(entry, snapshot) }

    // Load last agent message on demand when showing a permission / Bot work request.
    val wantsLastAgent = explicitRequest is ThreadRequest.Permission || explicitRequest is ThreadRequest.BotWorkRequest
    val permissionSessionId = entry.sessionId
    LaunchedEffect(wantsLastAgent, item.host.id, permissionSessionId, entry.askedAt, connected) {
        if (wantsLastAgent && permissionSessionId != null) {
            app.requests.ensureLastAgentText(item.host, permissionSessionId, entry.askedAt)
        }
    }
    val lastAgentText = if (wantsLastAgent && permissionSessionId != null) {
        item.host.cachedLastAgentMessage(permissionSessionId)
            ?: snapshot.lastAgentTextFor(item.host.id, permissionSessionId)
    } else {
        null
    }

    // Periodically tick relative age while the sheet is visible.
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val sessionSummary = (item.kind as? NeedItem.Kind.Session)?.summary
    val botMainKind = item.kind as? NeedItem.Kind.BotMain
    val isBotWorkSession = sessionSummary?.isBotWork == true || botMainKind?.isWorkSession == true
    val botMainTarget = explicitRequest?.let { req ->
        resolveBotWorkMainAnswerSession(
            isBotWorkSession = isBotWorkSession,
            request = req,
            needBot = bot,
        )
    }
    val botHomeHost = (bot?.hostId ?: botMainTarget?.first)?.let { app.hostById(it) } ?: item.host
    val botHomeState by botHomeHost.state.collectAsState()
    val matchingWorkReq = remember(isBotWorkSession, botMainKind?.workRequest, botHomeState.botRequests, item.hostState.botRequests, item.sessionId, sessionSummary?.bot?.requestId) {
        botMainKind?.workRequest ?: if (isBotWorkSession && item.sessionId != null) {
            findBotWorkRequest(
                requests = botHomeState.botRequests.ifEmpty { item.hostState.botRequests },
                workSessionId = item.sessionId!!,
                explicitRequestId = sessionSummary?.bot?.requestId,
            )
        } else {
            null
        }
    }
    var directRestricted by remember(item.id, explicitRequest?.id) { mutableStateOf(false) }
    val route = remember(
        explicitRequest,
        isBotWorkSession,
        item.host.id,
        item.sessionId,
        matchingWorkReq,
        bot,
        botMainTarget,
        botHomeHost.isOnline,
        directRestricted,
    ) {
        if (explicitRequest != null && (item.sessionId != null || explicitRequest is ThreadRequest.BotDelivery)) {
            resolveBotWorkApprovalRoute(
                isBotWorkSession = isBotWorkSession,
                request = explicitRequest,
                workHostId = item.host.id,
                workSessionId = item.sessionId ?: "",
                workRequest = matchingWorkReq,
                botHomeHostId = bot?.hostId ?: botMainTarget?.first,
                botHomeHostOnline = botHomeHost.isOnline,
                botMainSessionId = botMainTarget?.second ?: bot?.bot?.mainSessionId,
                directRestrictedByHost = directRestricted,
            )
        } else {
            null
        }
    }

    var sendingCustomReply by remember(entry.id) { mutableStateOf(false) }
    var customReplyError by remember(entry.id) { mutableStateOf<String?>(null) }

    fun submitRequestAnswer(decision: String, payload: Map<String, Any?>) {
        val req = explicitRequest ?: return
        val sid = item.sessionId ?: if (req is ThreadRequest.BotDelivery) req.entry.requestId else return
        val directRoute = route as? BotWorkApprovalRoute.Direct ?: return
        val targetHost = if (directRoute.targetHostId == botHomeHost.id) botHomeHost else item.host
        val fallbackHost = directRoute.fallbackHostId?.let { fhid ->
            if (fhid == botHomeHost.id) botHomeHost else app.hostById(fhid)
        }
        val targetConnected = if (targetHost.id != item.host.id) targetHost.isOnline else connected
        if (!targetConnected) return
        item.host.answers.answerWithFallback(
            trackingSessionId = sid,
            targetSessionId = directRoute.targetSessionId,
            targetClient = targetHost.client,
            request = req,
            decision = decision,
            payload = payload,
            fallbackClient = fallbackHost?.client,
            fallbackSessionId = directRoute.fallbackSessionId,
            onRestrictedFailure = { directRestricted = true },
            onAnswered = {
                if (targetHost.id != item.host.id) {
                    app.requests.invalidateSession(targetHost.id, directRoute.targetSessionId)
                    targetHost.scheduleRefresh()
                }
                if (fallbackHost != null && directRoute.fallbackSessionId != null) {
                    app.requests.invalidateSession(fallbackHost.id, directRoute.fallbackSessionId)
                    fallbackHost.scheduleRefresh()
                }
                onAnswered()
            },
        )
    }

    fun submitCustomReply() {
        val text = replyDraft.trim()
        if (text.isEmpty() || sendingCustomReply) return
        customReplyError = null
        val action = resolveBotApprovalReplyAction(explicitRequest, text) ?: return
        val targetName = bot?.name ?: item.title
        when (action) {
            is BotApprovalReplyAction.AnswerRequest -> {
                if (explicitRequest != null && route is BotWorkApprovalRoute.Direct) {
                    submitRequestAnswer(action.decision, action.payload)
                } else {
                    sendCustomReplyMessage(
                        text = text,
                        bot = bot,
                        botHomeHost = botHomeHost,
                        sessionHost = item.host,
                        sessionId = item.sessionId,
                        scope = scope,
                        onStart = { sendingCustomReply = true },
                        onSuccess = {
                            sendingCustomReply = false
                            app.showToast(if (isZh) "已发给 $targetName" else KettuStrings.tf("Sent to %@", targetName))
                            onToggleReplyMode(false)
                            onReplyDraftChange("")
                        },
                        onFailure = { msg ->
                            sendingCustomReply = false
                            customReplyError = msg
                        },
                    )
                }
            }
            is BotApprovalReplyAction.SendToBotChat -> {
                sendCustomReplyMessage(
                    text = action.text,
                    bot = bot,
                    botHomeHost = botHomeHost,
                    sessionHost = item.host,
                    sessionId = item.sessionId,
                    scope = scope,
                    onStart = { sendingCustomReply = true },
                    onSuccess = {
                        sendingCustomReply = false
                        app.showToast(if (isZh) "已发给 $targetName" else KettuStrings.tf("Sent to %@", targetName))
                        onToggleReplyMode(false)
                        onReplyDraftChange("")
                    },
                    onFailure = { msg ->
                        sendingCustomReply = false
                        customReplyError = msg
                    },
                )
            }
        }
    }

    val density = LocalDensity.current
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val imeBottomDp = with(density) { WindowInsets.ime.getBottom(density).toDp().value }
    val visibleBudgetDp = (screenHeightDp - imeBottomDp - 190f).coerceAtLeast(240f)
    val maxPageHeight = minOf(resolveRequestSheetMaxHeightDp(screenHeightDp), visibleBudgetDp).dp

    val cardShape = RoundedCornerShape(22.dp)
    val cardBorderMod = when {
        isCurrent && colors.isDark -> Modifier.border(1.dp, StarryTokens.WarmCardRimBrush, cardShape)
        isCurrent -> Modifier.border(1.dp, colors.attRing, cardShape)
        else -> Modifier.border(0.75.dp, colors.line, cardShape)
    }

    Surface(
        shape = cardShape,
        color = colors.card,
        shadowElevation = if (isCurrent) 8.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(cardBorderMod)
            .dropsPausedTaps()
            .alpha(if (connected) 1f else 0.65f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxPageHeight),
        ) {
            // Card Header: Avatar/Mark + Title + Age + Source facts + Kind pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .entersByItself()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box {
                    NeedItemMark(item = item, bot = bot, size = 34.dp)
                    AttentionDot(
                        size = 8.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp),
                    )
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
                            text = bot?.name ?: item.title,
                            style = KettuType.rowTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (item.node?.pinnedAt != null) {
                            KettuIconView(icon = KettuIcon.Pin, size = 12.dp, tint = colors.faint)
                        }
                        val meta = formatRequestMeta(entry, nowMs)
                        if (meta.isNotBlank()) {
                            Text(
                                text = "· $meta",
                                style = KettuType.tag.copy(fontSize = 11.5.sp),
                                color = colors.faint,
                                maxLines = 1,
                            )
                        }
                    }

                    // Facts row (project / work title / host)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        when (val kind = item.kind) {
                            is NeedItem.Kind.Session -> {
                                if (bot != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f, fill = false),
                                    ) {
                                        KettuIconView(icon = KettuIcon.Bot, size = 11.dp, tint = colors.ink3)
                                        Text(
                                            text = item.title,
                                            style = KettuType.tag.copy(fontSize = 12.sp),
                                            color = colors.ink3,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else if (item.parentTitle != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f, fill = false),
                                    ) {
                                        if (kind.summary.origin == SessionOrigin.SUBAGENT) {
                                            AgentMark(agentId = kind.summary.agentId, size = 11.dp)
                                        } else {
                                            KettuIconView(icon = KettuIcon.Subsession, size = 11.dp, tint = colors.ink3)
                                        }
                                        Text(
                                            text = item.parentTitle,
                                            style = KettuType.tag.copy(fontSize = 12.sp),
                                            color = colors.ink3,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else if (kind.summary.scratch) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        KettuIconView(icon = KettuIcon.Chat, size = 11.dp, tint = colors.ink3)
                                        Text(
                                            text = KettuStrings.t("No project"),
                                            style = KettuType.tag.copy(fontSize = 12.sp),
                                            color = colors.ink3,
                                            maxLines = 1,
                                        )
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f, fill = false),
                                    ) {
                                        ProjectIconMark(
                                            icon = item.hostState.projectIcon(kind.summary.projectPath),
                                            size = 12.dp,
                                            defaultTint = colors.ink3,
                                        )
                                        Text(
                                            text = item.hostState.projectName(kind.summary.projectPath),
                                            style = KettuType.tag.copy(fontSize = 12.sp),
                                            color = colors.ink3,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            is NeedItem.Kind.BotMain -> {
                                val projectLabel = kind.workRequest?.projectName?.takeIf { it.isNotBlank() }
                                    ?: kind.workRequest?.title?.takeIf { it.isNotBlank() }
                                    ?: kind.bot.name
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f, fill = false),
                                ) {
                                    KettuIconView(icon = KettuIcon.Bot, size = 11.dp, tint = colors.ink3)
                                    Text(
                                        text = projectLabel,
                                        style = KettuType.tag.copy(fontSize = 12.sp),
                                        color = colors.ink3,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            is NeedItem.Kind.Task -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f, fill = false),
                                ) {
                                    ProjectIconMark(
                                        icon = item.hostState.projectIcon(kind.task.projectPath),
                                        size = 12.dp,
                                        defaultTint = colors.ink3,
                                    )
                                    Text(
                                        text = item.hostState.projectName(kind.task.projectPath),
                                        style = KettuType.tag.copy(fontSize = 12.sp),
                                        color = colors.ink3,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            is NeedItem.Kind.Run -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f, fill = false),
                                ) {
                                    val path = kind.routine.projectPath
                                    if (!path.isNullOrBlank()) {
                                        ProjectIconMark(
                                            icon = item.hostState.projectIcon(path),
                                            size = 12.dp,
                                            defaultTint = colors.ink3,
                                        )
                                        Text(
                                            text = item.hostState.projectName(path),
                                            style = KettuType.tag.copy(fontSize = 12.sp),
                                            color = colors.ink3,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    } else {
                                        KettuIconView(icon = KettuIcon.Chat, size = 11.dp, tint = colors.ink3)
                                        Text(
                                            text = KettuStrings.t("No project"),
                                            style = KettuType.tag.copy(fontSize = 12.sp),
                                            color = colors.ink3,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        if (elsewhere || hostStates.size > 1 || item.hostState.name.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                HostSystemIcon(
                                    system = item.hostState.platform,
                                    size = 10.dp,
                                    tint = colors.ink3,
                                )
                                Text(
                                    text = item.hostState.name,
                                    style = KettuType.tag.copy(fontSize = 11.5.sp),
                                    color = colors.ink3,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                BotApprovalKindPill(badge = badge)
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.lineSubtle)

            // Card Body: switches cleanly between concrete approval details & inline custom reply
            AnimatedContent(
                targetState = replyMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "requestDrawerCardMode",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .animateContentSize(),
            ) { inReplyMode ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (inReplyMode) {
                        // Compact 2-line Pinned Context Strip so user keeps context above IME
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.codeBlock)
                                .border(
                                    0.6.dp,
                                    if (colors.isDark) colors.codeBlockRing else colors.lineSubtle,
                                    RoundedCornerShape(12.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            KettuIconView(
                                icon = waitingEntryIcon(entry, snapshot),
                                size = 14.dp,
                                tint = colors.attDot,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                Text(
                                    text = if (isZh) "针对以下待批内容回复" else "Replying regarding",
                                    style = KettuType.tag.copy(fontSize = 10.5.sp),
                                    color = colors.ink3,
                                )
                                Text(
                                    text = preview.text,
                                    style = if (preview.monospace) {
                                        KettuType.code.copy(fontSize = 12.sp)
                                    } else {
                                        KettuType.facts.copy(fontSize = 12.5.sp)
                                    },
                                    color = colors.ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        if (badge.quickReplies.isNotEmpty()) {
                            Text(
                                text = if (isZh) "快捷指示（点选即填入）" else "Quick replies",
                                style = KettuType.tag.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Medium),
                                color = colors.ink3,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                badge.quickReplies.forEach { chip ->
                                    val picked = replyDraft.trim() == chip
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (picked) colors.attTint else colors.subtle)
                                            .border(
                                                0.75.dp,
                                                if (picked) colors.attRing else colors.line,
                                                CircleShape,
                                            )
                                            .clickable { onReplyDraftChange(chip) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = chip,
                                            style = KettuType.tag.copy(
                                                fontSize = 12.sp,
                                                fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = if (picked) colors.att else colors.ink2,
                                        )
                                    }
                                }
                            }
                        }

                        val inputShape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(inputShape)
                                .background(colors.codeBlock)
                                .then(
                                    if (colors.isDark) {
                                        Modifier.warmFocusRim(shape = inputShape, cornerRadius = 14.dp)
                                    } else {
                                        Modifier.border(1.dp, colors.attRing, inputShape)
                                    },
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 68.dp, max = 140.dp),
                            ) {
                                if (replyDraft.isEmpty()) {
                                    Text(
                                        text = if (explicitRequest is ThreadRequest.BotChannelReply) {
                                            if (isZh) "输入你想改成的回复内容…" else "Write the edited reply to send…"
                                        } else {
                                            if (isZh) "告诉 ${bot?.name ?: item.title} 改做什么，或回复其他内容…" else KettuStrings.t("Tell the agent what to do instead…")
                                        },
                                        style = KettuType.facts.copy(fontSize = 13.5.sp),
                                        color = colors.faint,
                                    )
                                }
                                BasicTextField(
                                    value = replyDraft,
                                    onValueChange = onReplyDraftChange,
                                    textStyle = KettuType.facts.copy(
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = colors.ink,
                                    ),
                                    cursorBrush = SolidColor(colors.control),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            val routeHint = remember(explicitRequest, bot?.name, item.title, isZh) {
                                val resolved = resolveBotApprovalReplyAction(explicitRequest, "x")
                                val targetLabel = bot?.name ?: item.title
                                when {
                                    explicitRequest is ThreadRequest.BotChannelReply ->
                                        if (isZh) "将直接按你的新内容改写并发送" else "Sends your edited reply directly"
                                    resolved is BotApprovalReplyAction.AnswerRequest ->
                                        if (isZh) "将拒绝本次操作，并把新指示回传给 $targetLabel" else "Declines this step and sends your instruction back"
                                    else ->
                                        if (isZh) "将把这条消息直接发到 $targetLabel 对话中" else "Sends this message to the conversation"
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                KettuIconView(icon = KettuIcon.Sparkles, size = 12.dp, tint = colors.ink3)
                                Text(
                                    text = routeHint,
                                    style = KettuType.tag.copy(fontSize = 11.sp),
                                    color = colors.ink3,
                                )
                            }
                        }

                        customReplyError?.let { HostBanner(text = it) }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            KettuButton(
                                text = if (isZh) "返回审批" else KettuStrings.t("Back"),
                                style = KettuButtonStyle.Subtle,
                                enabled = !sendingCustomReply,
                                onClick = {
                                    customReplyError = null
                                    onToggleReplyMode(false)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            val sendLabel = if (explicitRequest is ThreadRequest.BotChannelReply) {
                                if (isZh) "改写并发送" else "Edit & send"
                            } else {
                                if (isZh) "发送回复" else KettuStrings.t("Send")
                            }
                            KettuButton(
                                text = if (sendingCustomReply) KettuStrings.t("Sending…") else sendLabel,
                                icon = KettuIcon.Send,
                                style = KettuButtonStyle.Primary,
                                enabled = connected && replyDraft.isNotBlank() && !sendingCustomReply,
                                onClick = ::submitCustomReply,
                                modifier = Modifier.weight(1.35f),
                            )
                        }
                    } else {
                        // Tinted "It just said" context block above permission requests
                        if (!lastAgentText.isNullOrBlank()) {
                            LastAgentContextBlock(
                                text = lastAgentText,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        when {
                            explicitSuggestion != null -> {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    KettuIconView(icon = KettuIcon.Workflow, size = 16.dp, tint = colors.attDot)
                                    Text(
                                        text = KettuStrings.tf(
                                            "Suggests running %@ as a workflow",
                                            explicitSuggestion.title ?: explicitSuggestion.task,
                                        ),
                                        style = KettuType.rowTitle.copy(fontSize = 14.5.sp),
                                        color = colors.ink,
                                    )
                                }
                            }
                            explicitRequest != null && (item.sessionId != null || explicitRequest is ThreadRequest.BotDelivery) -> {
                                val effectiveFailure = sessionAnswers.failure(explicitRequest)
                                if (route is BotWorkApprovalRoute.FallbackBanner) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = KettuStrings.t("Respond to this request in the Bot's chat."),
                                            style = KettuType.facts,
                                            color = colors.ink2,
                                        )
                                        KettuButton(
                                            text = KettuStrings.t("Open Bot chat"),
                                            icon = KettuIcon.Chat,
                                            style = KettuButtonStyle.Primary,
                                            compact = true,
                                            onClick = onOpen,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                } else {
                                    val directRoute = route as? BotWorkApprovalRoute.Direct
                                    val targetHost = if (directRoute?.targetHostId == botHomeHost.id) botHomeHost else item.host
                                    val targetConnected = if (targetHost.id != item.host.id) targetHost.isOnline else connected
                                    SheetThreadRequestBody(
                                        request = explicitRequest,
                                        failure = effectiveFailure,
                                        hostState = item.hostState,
                                        connected = targetConnected,
                                        onAnswer = ::submitRequestAnswer,
                                        onOpenSession = onOpen,
                                        onOpenRoutine = onOpenRoutine,
                                    )
                                }
                            }
                            item.kind is NeedItem.Kind.Task -> {
                                val kind = item.kind
                                val view = snapshot.taskViewFor(item.host.id, kind.task.id)
                                val need = item.taskNeed(view)
                                var busy by remember(kind.task.id) { mutableStateOf(false) }
                                var taskError by remember(kind.task.id) { mutableStateOf<String?>(null) }
                                val askingQuestion = (need as? TaskNeed.Asking)?.question?.takeIf { it.isNotBlank() }
                                    ?: if (need == null) kind.task.askingQuestionStep?.question?.takeIf { it.isNotBlank() } else null
                                val askingStepName = when {
                                    need is TaskNeed.Asking -> {
                                        val localeKey = if (KettuStrings.isChinese()) "zh-CN" else "en"
                                        view?.workflow?.stepName(need.stepId, localeKey)
                                            ?: kind.task.steps.firstOrNull { it.id == need.stepId }?.name
                                            ?: need.stepId
                                    }
                                    askingQuestion != null -> kind.task.askingQuestionStep?.name.orEmpty()
                                    else -> ""
                                }

                                if (askingQuestion != null) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        KettuIconView(icon = KettuIcon.ChatQuestion, size = 16.dp, tint = colors.attDot)
                                        Text(
                                            text = if (askingStepName.isNotBlank()) {
                                                KettuStrings.tf("Waiting for you · %@ (step)", askingStepName)
                                            } else {
                                                KettuStrings.t("Waiting for you (step)")
                                            },
                                            style = KettuType.rowTitle.copy(fontSize = 14.5.sp),
                                            color = colors.ink,
                                        )
                                    }
                                    KettuMarkdown(
                                        markdown = askingQuestion,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    KettuButton(
                                        text = KettuStrings.t("Open session to reply"),
                                        icon = KettuIcon.Chat,
                                        style = KettuButtonStyle.Primary,
                                        maxLines = Int.MAX_VALUE,
                                        onClick = onOpen,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        KettuIconView(icon = KettuIcon.Review, size = 16.dp, tint = colors.attDot)
                                        Text(
                                            text = taskNeedSummaryLine(need, view, kind.task, connected),
                                            style = KettuType.rowTitle.copy(fontSize = 14.5.sp),
                                            color = colors.ink,
                                        )
                                    }

                                    when (need) {
                                        is TaskNeed.Review -> {
                                            AnswerRow {
                                                KettuButton(
                                                    text = KettuStrings.t("Approve"),
                                                    style = KettuButtonStyle.Primary,
                                                    enabled = connected && !busy,
                                                    onClick = {
                                                        busy = true
                                                        taskError = null
                                                        scope.launch {
                                                            item.host.answers.givenHere(entry.id) {
                                                                runCatching {
                                                                    item.host.client.reviewRound(
                                                                        taskId = kind.task.id,
                                                                        roundId = need.roundId,
                                                                        approve = true,
                                                                        note = null,
                                                                    )
                                                                }
                                                            }.onSuccess {
                                                                item.host.scheduleRefresh()
                                                                onAnswered()
                                                            }.onFailure {
                                                                taskError = it.message ?: KettuStrings.t("Could not approve step")
                                                            }
                                                            busy = false
                                                        }
                                                    },
                                                    modifier = Modifier.mainAnswer().weight(1f),
                                                )
                                                KettuButton(
                                                    text = KettuStrings.t("Open task"),
                                                    style = KettuButtonStyle.Subtle,
                                                    onClick = onOpen,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        is TaskNeed.Stuck -> {
                                            AnswerRow {
                                                KettuButton(
                                                    text = KettuStrings.t("Retry step"),
                                                    style = KettuButtonStyle.Primary,
                                                    enabled = connected && !busy,
                                                    onClick = {
                                                        busy = true
                                                        taskError = null
                                                        scope.launch {
                                                            item.host.answers.givenHere(entry.id) {
                                                                runCatching {
                                                                    item.host.client.retryStep(
                                                                        taskId = kind.task.id,
                                                                        stepId = need.stepId,
                                                                        note = null,
                                                                    )
                                                                }
                                                            }.onSuccess {
                                                                item.host.scheduleRefresh()
                                                                onAnswered()
                                                            }.onFailure {
                                                                taskError = it.message ?: KettuStrings.t("Could not retry step")
                                                            }
                                                            busy = false
                                                        }
                                                    },
                                                    modifier = Modifier.mainAnswer().weight(1f),
                                                )
                                                KettuButton(
                                                    text = KettuStrings.t("Open task"),
                                                    style = KettuButtonStyle.Subtle,
                                                    onClick = onOpen,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        else -> {
                                            KettuButton(
                                                text = KettuStrings.t("Open task"),
                                                icon = KettuIcon.External,
                                                style = KettuButtonStyle.Primary,
                                                onClick = onOpen,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }

                                if (taskError != null) {
                                    HostBanner(text = taskError!!)
                                }
                            }
                            else -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (connected) {
                                        DotMatrix(size = 12.dp, color = colors.fox, animated = true)
                                    } else {
                                        KettuIconView(icon = KettuIcon.Clock, size = 15.dp, tint = colors.attDot)
                                    }
                                    Text(
                                        text = waitingEntrySummaryLine(entry, snapshot),
                                        style = KettuType.facts,
                                        color = colors.ink2,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    KettuButton(
                                        text = KettuStrings.t("Refresh"),
                                        icon = KettuIcon.Refresh,
                                        style = KettuButtonStyle.Subtle,
                                        compact = true,
                                        enabled = connected,
                                        onClick = onRefreshEntry,
                                        modifier = Modifier.weight(1f),
                                    )
                                    KettuButton(
                                        text = if (bot != null) KettuStrings.t("Open Bot chat") else KettuStrings.t("Open session"),
                                        icon = KettuIcon.Chat,
                                        style = KettuButtonStyle.Primary,
                                        compact = true,
                                        onClick = onOpen,
                                        modifier = Modifier.weight(1.2f),
                                    )
                                }
                            }
                        }

                        // Dedicated "Reply with something else…" trigger for every conversational/Bot approval card
                        if (item.kind !is NeedItem.Kind.Task && (bot != null || item.sessionId != null)) {
                            val triggerLabel = if (explicitRequest is ThreadRequest.BotChannelReply) {
                                if (isZh) "改写内容 / 回复其他…" else "Edit reply / write something else…"
                            } else {
                                if (isZh) "回复其他内容…" else "Reply with something else…"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.subtle.copy(alpha = 0.72f))
                                    .border(0.75.dp, colors.line, RoundedCornerShape(12.dp))
                                    .clickable(enabled = connected) {
                                        if (explicitRequest is ThreadRequest.BotChannelReply && replyDraft.isBlank()) {
                                            onReplyDraftChange(explicitRequest.entry.body)
                                        }
                                        onToggleReplyMode(true)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KettuIconView(
                                    icon = if (explicitRequest is ThreadRequest.BotChannelReply) KettuIcon.Edit else KettuIcon.Keyboard,
                                    size = 14.dp,
                                    tint = colors.ink2,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = triggerLabel,
                                    style = KettuType.facts.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                                    color = colors.ink2,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tinted "It just said" context block placed above a permission card in the request sheet.
 * Shows three lines with a subtle bottom fade when truncated; tapping toggles full expansion.
 */
@Composable
internal fun LastAgentContextBlock(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = Palette.colors
    val shape = RoundedCornerShape(12.dp)
    var expanded by remember(text) { mutableStateOf(false) }
    var overflowed by remember(text) { mutableStateOf(false) }
    val bgColor = colors.subtle

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(0.5.dp, colors.lineSubtle, shape)
            .clickable { expanded = !expanded }
            .animateContentSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = KettuStrings.t("It just said"),
                style = KettuType.tag.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink3,
                modifier = Modifier.weight(1f),
            )
            if (overflowed || expanded) {
                KettuIconView(
                    icon = if (expanded) KettuIcon.ChevronUp else KettuIcon.ChevronDown,
                    size = 13.dp,
                    tint = colors.ink3,
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = text.trim(),
                style = KettuType.facts.copy(lineHeight = 19.sp),
                color = colors.ink2,
                maxLines = if (expanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Clip,
                onTextLayout = { layout ->
                    if (!expanded) {
                        overflowed = layout.hasVisualOverflow
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (!expanded && overflowed) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, bgColor),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
internal fun SheetThreadRequestBody(
    request: ThreadRequest,
    failure: String?,
    hostState: HostUiState,
    connected: Boolean,
    onAnswer: (decision: String, payload: Map<String, Any?>) -> Unit,
    onOpenSession: () -> Unit,
    onOpenRoutine: (String) -> Unit,
) {
    val colors = Palette.colors
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.attTint),
            contentAlignment = Alignment.Center,
        ) {
            KettuIconView(icon = requestIcon(request), size = 13.dp, tint = colors.attDot)
        }
        Text(
            text = formatRequestHeaderHeadline(requestHeadline(request, hostState.name)),
            style = KettuType.rowTitle.copy(fontSize = 14.5.sp),
            color = colors.ink,
            maxLines = REQUEST_HEADER_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
            softWrap = true,
            modifier = Modifier.weight(1f),
        )
    }

    RequestInteractiveContent(
        request = request,
        compact = false,
        onAnswer = { decision, payload ->
            if (connected) onAnswer(decision, payload)
        },
        onOpenSession = onOpenSession,
        hostState = hostState,
        onOpenRoutine = onOpenRoutine,
    )

    if (failure != null) {
        HostBanner(text = failure)
    }
}

/** Source mark for a pending request: Bot avatar, agent bubble, or segmented task ring. */
@Composable
internal fun NeedItemMark(
    item: NeedItem,
    bot: NeedBot?,
    size: Dp = 30.dp,
) {
    val colors = Palette.colors
    if (bot != null && bot.bot != null) {
        BotAvatarView(
            avatar = bot.bot.avatar,
            name = bot.name,
            size = size,
            host = item.host,
            botId = bot.botId,
        )
    } else {
        when (val kind = item.kind) {
            is NeedItem.Kind.Session -> {
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(colors.subtle),
                    contentAlignment = Alignment.Center,
                ) {
                    AgentMark(
                        agentId = kind.summary.agentId,
                        size = size * 0.56f,
                        color = item.hostState.agentColor(kind.summary.agentId),
                        dotRingColor = colors.subtle,
                    )
                }
            }
            is NeedItem.Kind.BotMain -> {
                BotAvatarView(
                    avatar = kind.bot.avatar,
                    name = kind.bot.name,
                    size = size,
                    host = item.host,
                    botId = kind.bot.id,
                    isPrivate = kind.bot.isPrivate,
                )
            }
            is NeedItem.Kind.Task -> {
                WorkflowSegmentedRing(
                    steps = kind.task.steps.map { step ->
                        when (step.state) {
                            StepState.DONE -> SegmentStepState.Done
                            StepState.RUNNING -> SegmentStepState.Running
                            StepState.NEEDS_YOU -> SegmentStepState.Waiting
                            StepState.ERROR -> SegmentStepState.Failed
                            else -> SegmentStepState.Pending
                        }
                    },
                    size = size,
                )
            }
            is NeedItem.Kind.Run -> {
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(colors.subtle),
                    contentAlignment = Alignment.Center,
                ) {
                    AgentMark(agentId = kind.routine.agentId, size = size * 0.56f)
                }
            }
        }
    }
}

/** Single-line summary of what a [WaitingRequestEntry] is asking for. */
internal fun waitingEntrySummaryLine(entry: WaitingRequestEntry, snapshot: RequestStore.Snapshot): String {
    entry.suggestion?.let { s ->
        return KettuStrings.tf("Suggests a workflow: %@", s.title ?: s.task)
    }
    entry.request?.let { req ->
        return requestHeadline(req, entry.hostState.name)
    }
    return needItemSummaryLine(entry.needItem, snapshot)
}

internal fun waitingEntryIcon(entry: WaitingRequestEntry, snapshot: RequestStore.Snapshot): KettuIcon {
    if (entry.suggestion != null) return KettuIcon.Workflow
    entry.request?.let { return requestIcon(it) }
    return needItemIcon(entry.needItem, snapshot)
}

/** Single-line summary of what a [NeedItem] is asking for. */
internal fun needItemSummaryLine(item: NeedItem, snapshot: RequestStore.Snapshot): String {
    val connected = item.hostState.linkVisual == HostLinkVisual.Online
    when (val kind = item.kind) {
        is NeedItem.Kind.BotMain -> {
            val sid = kind.sessionId
            if (sid != null) {
                snapshot.suggestionFor(item.host.id, sid)?.let { s ->
                    return KettuStrings.tf("Suggests a workflow: %@", s.title ?: s.task)
                }
                val ask = snapshot.waitingRequestsFor(item.host.id, sid).firstOrNull()
                if (ask != null) return requestHeadline(ask, item.hostState.name)
            }
            return if (kind.bot.needsYouCount > 1) {
                KettuStrings.tf("%lld waiting", kind.bot.needsYouCount)
            } else {
                KettuStrings.t("Needs your answer")
            }
        }
        is NeedItem.Kind.Task -> {
            val view = snapshot.taskViewFor(item.host.id, kind.task.id)
            return taskNeedSummaryLine(item.taskNeed(view), view, kind.task, connected)
        }
        is NeedItem.Kind.Session -> {
            snapshot.suggestionFor(item.host.id, kind.summary.id)?.let { s ->
                return KettuStrings.tf("Suggests a workflow: %@", s.title ?: s.task)
            }
            val ask = snapshot.waitingRequestsFor(item.host.id, kind.summary.id).firstOrNull()
            if (ask != null) return requestHeadline(ask, item.hostState.name)
            return if (connected) KettuStrings.t("Reading the request…") else KettuStrings.t("Waiting for you (board)")
        }
        is NeedItem.Kind.Run -> {
            val ask = snapshot.waitingRequestsFor(item.host.id, kind.sessionId).firstOrNull()
            if (ask != null) return requestHeadline(ask, item.hostState.name)
            return if (connected) KettuStrings.t("Reading the request…") else KettuStrings.t("Waiting for you (board)")
        }
    }
}

internal fun needItemIcon(item: NeedItem, snapshot: RequestStore.Snapshot): KettuIcon {
    if (item.kind is NeedItem.Kind.Task) {
        val view = snapshot.taskViewFor(item.host.id, item.kind.task.id)
        val need = item.taskNeed(view)
        val hasQuestion = (need as? TaskNeed.Asking)?.question?.isNotBlank() == true ||
            (need == null && item.kind.task.askingQuestionStep != null)
        return if (hasQuestion) KettuIcon.ChatQuestion else KettuIcon.Review
    }
    val sid = item.sessionId ?: return KettuIcon.Clock
    if (snapshot.suggestionFor(item.host.id, sid) != null) return KettuIcon.Workflow
    return snapshot.waitingRequestsFor(item.host.id, sid).firstOrNull()?.let { requestIcon(it) }
        ?: KettuIcon.Clock
}

internal fun taskNeedSummaryLine(
    need: TaskNeed?,
    view: TaskView?,
    task: TaskSummary,
    connected: Boolean,
): String {
    fun stepName(stepId: String): String =
        task.steps.firstOrNull { it.id == stepId }?.name
            ?: view?.workflow?.steps?.firstOrNull { it.id == stepId }?.name
            ?: stepId

    return when (need) {
        is TaskNeed.Review -> KettuStrings.tf("%@ is waiting for your review", stepName(need.stepId))
        is TaskNeed.Person -> KettuStrings.tf("Your turn: %@", stepName(need.stepId))
        is TaskNeed.Asking -> need.question?.takeIf { it.isNotBlank() }?.let(::formatWorkflowQuestionPreview)
            ?: if (connected) KettuStrings.t("Reading what it waits for…") else KettuStrings.t("Waiting for you (board)")
        is TaskNeed.Stuck -> KettuStrings.tf("%@ is stuck", stepName(need.stepId))
        is TaskNeed.Blocked -> KettuStrings.tf("%@ can’t start", stepName(need.stepId))
        is TaskNeed.EndMerge -> KettuStrings.t("The task’s branch didn’t merge at the end")
        is TaskNeed.CircuitBreaker -> KettuStrings.t("Task paused by circuit breaker")
        else -> task.askingQuestionStep?.question?.let(::formatWorkflowQuestionPreview)
            ?: if (connected) KettuStrings.t("Reading what it waits for…") else KettuStrings.t("Waiting for you (board)")
    }
}

private fun formatRequestMeta(entry: WaitingRequestEntry, nowMs: Long): String {
    val ago = formatCompactRelativeMs(entry.askedAt.toLong(), nowMs)
    val item = entry.needItem
    if (item.kind is NeedItem.Kind.Task) {
        val total = item.kind.task.steps.size
        val done = item.kind.task.steps.count { it.state == StepState.DONE }
        if (total > 0) return "$done/$total · $ago"
    }
    return ago
}

internal fun formatCompactRelativeMs(epochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    if (epochMs <= 0L) return ""
    val diffSec = max(0L, (nowMs - epochMs) / 1000L)
    return when {
        diffSec < 60L -> KettuStrings.t("Now")
        diffSec < 3600L -> KettuStrings.tf("%dm", (diffSec / 60L).toInt())
        diffSec < 86400L -> KettuStrings.tf("%dh", (diffSec / 3600L).toInt())
        diffSec < 7 * 86400L -> KettuStrings.tf("%dd", (diffSec / 86400L).toInt())
        else -> KettuStrings.tf("%dw", (diffSec / (7 * 86400L)).toInt())
    }
}
