package sh.kettu.android.ui.bots

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import sh.kettu.android.app.HostModel
import sh.kettu.android.app.HostUiState
import sh.kettu.android.app.KettuStrings
import sh.kettu.android.app.NeedBot
import sh.kettu.android.app.RequestStore
import sh.kettu.android.app.WaitingRequestEntry
import sh.kettu.android.theme.KettuIcon
import sh.kettu.android.theme.KettuIconView
import sh.kettu.android.theme.KettuType
import sh.kettu.android.theme.Palette
import sh.kettu.android.ui.requests.buildPermissionRequestPresentation
import sh.kettu.android.ui.requests.waitingEntrySummaryLine
import sh.kettu.kit.model.PendingPermission
import sh.kettu.kit.model.PermissionKind
import sh.kettu.kit.model.ThreadRequest
import sh.kettu.kit.model.ToolEntry
import sh.kettu.kit.model.UserContent

// ============================================================================
// Pure state, preview & protocol routing helpers for the swipeable approval drawer
// ============================================================================

/** Filters global [WaitingRequestEntry] items down to Bot-owned approvals (optionally for one Bot). */
internal fun filterBotWaitingEntries(
    entries: List<WaitingRequestEntry>,
    hostStates: Map<String, HostUiState>,
    botKey: String? = null,
): List<WaitingRequestEntry> = entries.filter { entry ->
    val needBot = entry.needItem.bot(hostStates) ?: return@filter false
    botKey == null || "${needBot.hostId}/${needBot.botId}" == botKey
}

/** How a custom "reply with something else" message submits for a pending approval card. */
internal sealed class BotApprovalReplyAction {
    /** Answers the waiting request directly with a protocol payload (e.g. reject-with-note or edited channel reply). */
    data class AnswerRequest(
        val decision: String,
        val payload: Map<String, Any?>,
    ) : BotApprovalReplyAction()

    /** Sends the user's message directly into the Bot/session conversation without destructively discarding pending work. */
    data class SendToBotChat(val text: String) : BotApprovalReplyAction()
}

/**
 * Resolves the exact protocol action when the user writes custom content in the approval drawer:
 * - Permission / PlanApproval / escalated BotWorkRequest (permission/plan) -> `reject_once` + `note`
 * - BotChannelReply -> `send` + edited `text`
 * - Decision -> `revise` + `note`
 * - Access grants, Delivery, Questions, Elicitation, or unsynced placeholders -> send directly to Bot/session chat
 */
internal fun resolveBotApprovalReplyAction(
    request: ThreadRequest?,
    customText: String,
): BotApprovalReplyAction? {
    val trimmed = customText.trim()
    if (trimmed.isEmpty()) return null
    return when (request) {
        is ThreadRequest.Permission -> rejectPermissionWithNote(request.permission.options, trimmed)
        is ThreadRequest.PlanApproval -> rejectPermissionWithNote(request.permission.options, trimmed)
        is ThreadRequest.BotWorkRequest -> {
            val sub = resolveBotWorkApprovalSubRequest(request.entry)
            val options = request.entry.permission?.options.orEmpty()
            if (sub is ThreadRequest.Permission || sub is ThreadRequest.PlanApproval) {
                rejectPermissionWithNote(options, trimmed)
            } else {
                BotApprovalReplyAction.SendToBotChat(trimmed)
            }
        }
        is ThreadRequest.BotChannelReply -> BotApprovalReplyAction.AnswerRequest(
            decision = "send",
            payload = mapOf("text" to trimmed),
        )
        is ThreadRequest.Decision -> BotApprovalReplyAction.AnswerRequest(
            decision = "revise",
            payload = mapOf("note" to trimmed),
        )
        else -> BotApprovalReplyAction.SendToBotChat(trimmed)
    }
}

private fun rejectPermissionWithNote(
    options: List<PendingPermission.Option>,
    note: String,
): BotApprovalReplyAction.AnswerRequest {
    val rejectOpt = options.firstOrNull { it.note == true }
        ?: options.firstOrNull { it.kind == PermissionKind.REJECT_ONCE }
        ?: options.firstOrNull { !it.kind.allows }
    val decision = rejectOpt?.kind?.rawValue ?: "reject_once"
    val payload = buildMap<String, Any?> {
        if (rejectOpt != null) put("optionId", rejectOpt.id)
        put("note", note)
    }
    return BotApprovalReplyAction.AnswerRequest(decision = decision, payload = payload)
}

internal enum class BotApprovalTone { Attention, Control, Violet, Success }

internal data class BotApprovalKindBadge(
    val label: String,
    val shortTabSuffix: String,
    val tone: BotApprovalTone,
    val quickReplies: List<String>,
)

internal fun botApprovalKindBadge(
    request: ThreadRequest?,
    isChinese: Boolean = KettuStrings.isChinese(),
): BotApprovalKindBadge {
    val effective = if (request is ThreadRequest.BotWorkRequest) {
        resolveBotWorkApprovalSubRequest(request.entry) ?: request
    } else {
        request
    }
    return when (effective) {
        is ThreadRequest.Permission -> {
            val isCmd = effective.tool.toolKind == ToolEntry.Kind.EXECUTE
            BotApprovalKindBadge(
                label = if (isChinese) (if (isCmd) "命令执行" else "权限确认") else (if (isCmd) "Command" else "Permission"),
                shortTabSuffix = if (isChinese) (if (isCmd) "命令" else "权限") else (if (isCmd) "Cmd" else "Perm"),
                tone = BotApprovalTone.Attention,
                quickReplies = if (isChinese) {
                    listOf("先别执行，换个更稳妥的方案", "先只读检查，不要改动", "把具体改动范围先列给我")
                } else {
                    listOf("Skip this and try a safer approach", "Read-only check first", "List the exact changes first")
                },
            )
        }
        is ThreadRequest.BotChannelReply -> BotApprovalKindBadge(
            label = if (isChinese) "群聊回复" else "Group reply",
            shortTabSuffix = if (isChinese) "群回复" else "Reply",
            tone = BotApprovalTone.Control,
            quickReplies = if (isChinese) {
                listOf("语气更简洁一点，直接给结论", "先暂缓发送，稍后我确认后再发", "补充一下预计完成时间再发")
            } else {
                listOf("Make it shorter and more direct", "Hold off for now", "Add an ETA before sending")
            },
        )
        is ThreadRequest.BotTargetAccess -> BotApprovalKindBadge(
            label = if (isChinese) "目录授权" else "Folder access",
            shortTabSuffix = if (isChinese) "目录" else "Access",
            tone = BotApprovalTone.Violet,
            quickReplies = if (isChinese) {
                listOf("只给只读权限，不要修改文件", "先说明具体要查哪些文件")
            } else {
                listOf("Read-only access only", "Explain which files you need first")
            },
        )
        is ThreadRequest.BotSshAccess -> BotApprovalKindBadge(
            label = if (isChinese) "SSH 授权" else "SSH access",
            shortTabSuffix = "SSH",
            tone = BotApprovalTone.Violet,
            quickReplies = if (isChinese) {
                listOf("仅允许只读排查命令", "先告诉我打算执行哪几条命令")
            } else {
                listOf("Read-only inspection only", "Share the exact commands first")
            },
        )
        is ThreadRequest.BotDelivery -> BotApprovalKindBadge(
            label = if (isChinese) "交付审批" else "Delivery",
            shortTabSuffix = if (isChinese) "交付" else "Deliver",
            tone = BotApprovalTone.Success,
            quickReplies = if (isChinese) {
                listOf("先补齐单测和校验再提交", "把 diff 摘要发我先核对一遍")
            } else {
                listOf("Add tests before pushing", "Summarize the diff first")
            },
        )
        is ThreadRequest.PlanApproval -> BotApprovalKindBadge(
            label = if (isChinese) "计划审批" else "Plan",
            shortTabSuffix = if (isChinese) "计划" else "Plan",
            tone = BotApprovalTone.Control,
            quickReplies = if (isChinese) {
                listOf("先只做第一步并给我看结果", "精简方案，先不改公共接口")
            } else {
                listOf("Do step 1 first and check back", "Keep the scope smaller")
            },
        )
        is ThreadRequest.Questions -> BotApprovalKindBadge(
            label = if (isChinese) "需要补充" else "Question",
            shortTabSuffix = if (isChinese) "提问" else "Ask",
            tone = BotApprovalTone.Control,
            quickReplies = if (isChinese) {
                listOf("按你的推荐方案直接推进", "先给我对比两个选项的利弊")
            } else {
                listOf("Go with your recommended option", "Compare the trade-offs first")
            },
        )
        is ThreadRequest.BotChange -> BotApprovalKindBadge(
            label = if (isChinese) "Bot 变更" else "Bot change",
            shortTabSuffix = if (isChinese) "变更" else "Bot",
            tone = BotApprovalTone.Violet,
            quickReplies = if (isChinese) {
                listOf("先保留现有权限范围不要扩大")
            } else {
                listOf("Keep existing permissions unchanged")
            },
        )
        else -> BotApprovalKindBadge(
            label = if (isChinese) "待确认" else "Approval",
            shortTabSuffix = if (isChinese) "待批" else "Wait",
            tone = BotApprovalTone.Attention,
            quickReplies = if (isChinese) {
                listOf("先暂停一下，补充更多细节给我")
            } else {
                listOf("Pause and share more details first")
            },
        )
    }
}

internal data class BotApprovalPreview(
    val text: String,
    val monospace: Boolean,
)

/** Builds a concrete, security-safe preview line describing what a pending card actually asks for. */
internal fun botApprovalPreview(
    entry: WaitingRequestEntry,
    snapshot: RequestStore.Snapshot,
): BotApprovalPreview {
    val req = entry.request
    val effective = if (req is ThreadRequest.BotWorkRequest) {
        resolveBotWorkApprovalSubRequest(req.entry) ?: req
    } else {
        req
    }
    return when (effective) {
        is ThreadRequest.Permission -> {
            val pres = buildPermissionRequestPresentation(effective)
            val isMono = pres.targetText != null && (
                effective.tool.toolKind == ToolEntry.Kind.EXECUTE ||
                    effective.tool.toolKind == ToolEntry.Kind.EDIT ||
                    effective.tool.toolKind == ToolEntry.Kind.READ ||
                    effective.tool.toolKind == ToolEntry.Kind.DELETE ||
                    effective.tool.toolKind == ToolEntry.Kind.MOVE
                )
            BotApprovalPreview(
                text = pres.line.ifBlank { waitingEntrySummaryLine(entry, snapshot) },
                monospace = isMono,
            )
        }
        is ThreadRequest.BotChannelReply -> {
            val body = effective.entry.body.trim()
            val ask = effective.entry.ask?.text?.trim().orEmpty()
            val target = effective.entry.chatTitle?.takeIf { it.isNotBlank() } ?: effective.entry.channelTitle
            val snippet = when {
                body.isNotEmpty() -> body
                ask.isNotEmpty() -> ask
                else -> waitingEntrySummaryLine(entry, snapshot)
            }
            BotApprovalPreview(
                text = if (target.isNotBlank() && body.isNotEmpty()) "$target: $snippet" else snippet,
                monospace = false,
            )
        }
        is ThreadRequest.BotTargetAccess -> {
            val target = effective.entry.requestedProjectPath?.takeIf { it.isNotBlank() }
                ?: effective.entry.requestedProjectName?.takeIf { it.isNotBlank() }
                ?: effective.entry.hostName
            BotApprovalPreview(
                text = target.ifBlank { waitingEntrySummaryLine(entry, snapshot) },
                monospace = !effective.entry.requestedProjectPath.isNullOrBlank(),
            )
        }
        is ThreadRequest.BotSshAccess -> {
            val target = effective.entry.alias.ifBlank { effective.entry.endpoint }
            BotApprovalPreview(
                text = target.ifBlank { waitingEntrySummaryLine(entry, snapshot) },
                monospace = true,
            )
        }
        is ThreadRequest.BotDelivery -> {
            val branch = effective.entry.branch?.takeIf { it.isNotBlank() }
            val summary = effective.entry.delivery.summary.trim()
            val line = listOfNotNull(branch, summary.takeIf { it.isNotEmpty() }).joinToString(" · ")
            BotApprovalPreview(
                text = line.ifBlank { waitingEntrySummaryLine(entry, snapshot) },
                monospace = branch != null && summary.isEmpty(),
            )
        }
        else -> BotApprovalPreview(
            text = waitingEntrySummaryLine(entry, snapshot),
            monospace = false,
        )
    }
}

/** Sends a custom message directly to a Bot chat or regular session from the approval drawer. */
internal fun sendCustomReplyMessage(
    text: String,
    bot: NeedBot?,
    botHomeHost: HostModel,
    sessionHost: HostModel,
    sessionId: String?,
    scope: CoroutineScope,
    onStart: () -> Unit,
    onSuccess: () -> Unit,
    onFailure: (String) -> Unit,
) {
    if (bot != null && bot.botId.isNotBlank()) {
        if (!botHomeHost.isOnline) {
            onFailure(KettuStrings.t("Computer is offline"))
            return
        }
        val chatId = bot.chatId
            ?: bot.bot?.defaultChat?.id
            ?: bot.bot?.defaultChatId
            ?: "main"
        onStart()
        scope.launch {
            runCatching {
                botHomeHost.sendOnce.send(
                    place = "approvalDrawer",
                    to = bot.botId,
                    sent = listOf(chatId, text),
                ) { requestId ->
                    botHomeHost.sendBotChat(
                        botId = bot.botId,
                        chatId = chatId,
                        text = text,
                        content = listOf(UserContent.Text(text)),
                        requestId = requestId,
                    ).getOrThrow()
                }
            }.onSuccess {
                onSuccess()
            }.onFailure { err ->
                if (err is CancellationException) throw err
                onFailure(botHomeHost.sendFailureWords(err) ?: KettuStrings.t("Action failed"))
            }
        }
        return
    }
    if (sessionId.isNullOrBlank()) {
        onFailure(KettuStrings.t("Action failed"))
        return
    }
    if (!sessionHost.isOnline) {
        onFailure(KettuStrings.t("Computer is offline"))
        return
    }
    onStart()
    scope.launch {
        runCatching {
            sessionHost.sendOnce.send(
                place = "approvalDrawerSession",
                to = sessionId,
                sent = listOf(text),
            ) { requestId ->
                sessionHost.client.prompt(
                    sessionId = sessionId,
                    content = listOf(UserContent.Text(text)),
                    requestId = requestId,
                )
            }
        }.onSuccess {
            onSuccess()
        }.onFailure { err ->
            if (err is CancellationException) throw err
            onFailure(sessionHost.sendFailureWords(err) ?: KettuStrings.t("Action failed"))
        }
    }
}

@Composable
internal fun BotApprovalKindPill(badge: BotApprovalKindBadge) {
    val colors = Palette.colors
    val (bg, fg, border) = when (badge.tone) {
        BotApprovalTone.Attention -> Triple(colors.attTint, colors.att, colors.attRing)
        BotApprovalTone.Control -> Triple(colors.controlTint, colors.primaryInk, colors.control.copy(alpha = 0.28f))
        BotApprovalTone.Violet -> Triple(colors.violetTint, colors.violet, colors.violet.copy(alpha = 0.28f))
        BotApprovalTone.Success -> Triple(colors.successTint, colors.success, colors.successEdge)
    }
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(0.6.dp, border, CircleShape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = badge.label,
            style = KettuType.tag.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
internal fun DrawerCircleIconBtn(
    icon: KettuIcon,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = Palette.colors
    Box(
        modifier = Modifier
            .size(30.dp)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
            }
            .clip(CircleShape)
            .background(colors.subtle)
            .border(0.6.dp, colors.line, CircleShape)
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        KettuIconView(icon = icon, size = 14.dp, tint = colors.ink)
    }
}
