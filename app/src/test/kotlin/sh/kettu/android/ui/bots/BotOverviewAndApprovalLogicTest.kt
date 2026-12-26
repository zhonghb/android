package sh.kettu.android.ui.bots

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import sh.kettu.android.app.dropSupersededPlaceholders
import sh.kettu.android.app.requestDedupKey
import sh.kettu.android.app.synthesizeBotDeliveryRequest
import sh.kettu.kit.model.BotChannelReplyEntry
import sh.kettu.kit.model.BotChannelReplyWait
import sh.kettu.kit.model.BotDelivery
import sh.kettu.kit.model.BotDeliveryChoice
import sh.kettu.kit.model.BotDeliveryEntry
import sh.kettu.kit.model.BotGrantAsk
import sh.kettu.kit.model.BotHandoffStatus
import sh.kettu.kit.model.BotHandoffView
import sh.kettu.kit.model.BotPausedCall
import sh.kettu.kit.model.BotRequest
import sh.kettu.kit.model.BotRequestStatus
import sh.kettu.kit.model.BotSpaceList
import sh.kettu.kit.model.BotTargetAccessEntry
import sh.kettu.kit.model.BotTaskSections
import sh.kettu.kit.model.BotView
import sh.kettu.kit.model.BotWorkRequestEntry
import sh.kettu.kit.model.BotWorkspaceEntry
import sh.kettu.kit.model.DecisionEntry
import sh.kettu.kit.model.PendingPermission
import sh.kettu.kit.model.PermissionKind
import sh.kettu.kit.model.ThreadRequest
import sh.kettu.kit.model.ToolEntry

class BotOverviewAndApprovalLogicTest {

    @Test
    fun `computeBotOverviewStats reconciles tasks memory and files accurately`() {
        val now = 1_700_000_000_000.0
        val requests = listOf(
            BotRequest(id = "r1", botId = "b1", status = BotRequestStatus.WaitingUser, createdAt = now - 5_000.0),
            BotRequest(id = "r2", botId = "b1", status = BotRequestStatus.Running, createdAt = now - 4_000.0),
            BotRequest(id = "r3", botId = "b1", status = BotRequestStatus.Queued, createdAt = now - 3_000.0),
            BotRequest(id = "r4", botId = "b1", status = BotRequestStatus.WaitingHost, createdAt = now - 2_000.0),
            BotRequest(id = "r5", botId = "b1", status = BotRequestStatus.Delivered, createdAt = now - 1_000.0, updatedAt = now),
            BotRequest(id = "r6", botId = "b1", status = BotRequestStatus.Failed, createdAt = now - 1_000.0, updatedAt = now),
        )
        val sections = BotTaskSections.build(requests, nowMs = now)
        val bot = BotView(
            id = "b1",
            name = "Deploy Bot",
            needsYouCount = 1,
            activeCount = 2,
            pendingHostCount = 1,
            todayCount = 6,
            memoryCount = 4,
            grantAsks = listOf(BotGrantAsk(sessionId = "s1", entryId = "e1")),
            channelReplies = listOf(BotChannelReplyWait(id = "cr1", chatId = "c1", sessionId = "s1", entryId = "e2", channelKey = "feishu")),
            handoffs = listOf(BotHandoffView(id = "h1", toBotId = "b2", status = BotHandoffStatus.RUNNING)),
            pausedCalls = listOf(BotPausedCall(id = "p1")),
        )
        val space = BotSpaceList(
            botId = "b1",
            notes = listOf(BotWorkspaceEntry(name = "n.md", path = "notes/n.md")),
            inbox = listOf(BotWorkspaceEntry(name = "i.pdf", path = "inbox/i.pdf")),
            temp = listOf(BotWorkspaceEntry(name = "t.log", path = "temp/t.log")),
        )

        val stats = computeBotOverviewStats(
            bot = bot,
            botRequestsLoaded = true,
            taskSections = sections,
            memoryEntriesCount = 5, // paged preview cap
            memoryTotalCount = 18, // full external provider total
            memoryDegraded = false,
            pendingMemoryProposalsCount = 2,
            spaceList = space,
        )

        // waiting = max(1, 1) + 1 grant + 1 channelReply = 3
        assertEquals(3, stats.waitingTasksCount)
        // running = 1 running req + 1 running handoff = 2
        assertEquals(2, stats.runningTasksCount)
        // open = 3 waiting + max(2+1 queued, 2 active) + 1 waitingHost + 1 pausedCall = 8
        assertEquals(8, stats.openTasksCount)
        // total = 8 open + 1 todayDone + 1 notDone = 10
        assertEquals(10, stats.totalTasksCount)
        // external memory uses exact total (18), NOT capped at preview size (5)
        assertEquals(18, stats.memoryCount)
        assertEquals(2, stats.pendingMemoryProposalsCount)
        // files = notes + inbox + temp = 3
        assertEquals(3, stats.filesCount)
    }

    @Test
    fun `computeBotOverviewStats handles unloaded cache degraded memory and builtin deletion`() {
        val cachedBot = BotView(
            id = "b1",
            name = "Ops Bot",
            needsYouCount = 2,
            activeCount = 1,
            pendingHostCount = 1,
            todayCount = 5,
            memoryCount = 12,
        )

        // Before requests/memory/space RPCs return, falls back cleanly to cached BotView counts & null filesCount
        val initial = computeBotOverviewStats(
            bot = cachedBot,
            botRequestsLoaded = false,
            taskSections = BotTaskSections(),
            memoryEntriesCount = 0,
            memoryTotalCount = null,
            memoryDegraded = false,
            pendingMemoryProposalsCount = 0,
            spaceList = null,
        )
        assertEquals(2, initial.waitingTasksCount)
        assertEquals(1, initial.runningTasksCount)
        assertEquals(5, initial.totalTasksCount)
        assertEquals(12, initial.memoryCount)
        assertNull(initial.filesCount)

        // After builtin memory deletion, exact fetched count (7) wins over stale bot.memoryCount (12)
        val afterDelete = computeBotOverviewStats(
            bot = cachedBot,
            botRequestsLoaded = true,
            taskSections = BotTaskSections(),
            memoryEntriesCount = 7,
            memoryTotalCount = 7,
            memoryDegraded = false,
            pendingMemoryProposalsCount = 0,
            spaceList = BotSpaceList.empty("b1"),
        )
        assertEquals(7, afterDelete.memoryCount)
        assertEquals(0, afterDelete.filesCount)

        // When memory layer is degraded, count reports 0 with degraded flag set
        val degraded = computeBotOverviewStats(
            bot = cachedBot,
            botRequestsLoaded = true,
            taskSections = BotTaskSections(),
            memoryEntriesCount = 0,
            memoryTotalCount = 0,
            memoryDegraded = true,
            pendingMemoryProposalsCount = 0,
            spaceList = BotSpaceList.empty("b1"),
        )
        assertTrue(degraded.memoryDegraded)
        assertEquals(0, degraded.memoryCount)
    }

    @Test
    fun `resolveBotApprovalReplyAction maps each Bot request type to its safe protocol action`() {
        assertNull(resolveBotApprovalReplyAction(null, "   "))

        val permOpts = listOf(
            PendingPermission.Option(id = "opt-allow", name = "Allow", kind = PermissionKind.ALLOW_ONCE),
            PendingPermission.Option(id = "opt-reject-note", name = "Reject with note", kind = PermissionKind.REJECT_ONCE, note = true),
        )
        val perm = PendingPermission(requestId = "perm-1", options = permOpts)
        val tool = ToolEntry(id = "t1", title = "git push", toolKind = ToolEntry.Kind.EXECUTE)

        // Direct Permission -> reject_once with note & optionId
        val permAction = resolveBotApprovalReplyAction(ThreadRequest.Permission(tool, perm), "  push to preview instead  ")
        assertEquals(
            BotApprovalReplyAction.AnswerRequest(
                decision = "reject_once",
                payload = mapOf("optionId" to "opt-reject-note", "note" to "push to preview instead"),
            ),
            permAction,
        )

        // Escalated BotWorkRequest carrying Permission -> reject_once with note
        val workAction = resolveBotApprovalReplyAction(
            ThreadRequest.BotWorkRequest(BotWorkRequestEntry(id = "w1", toolTitle = "Bash", permission = perm)),
            "run tests only",
        )
        assertEquals(
            BotApprovalReplyAction.AnswerRequest(
                decision = "reject_once",
                payload = mapOf("optionId" to "opt-reject-note", "note" to "run tests only"),
            ),
            workAction,
        )

        // BotChannelReply -> send edited text directly
        val replyAction = resolveBotApprovalReplyAction(
            ThreadRequest.BotChannelReply(BotChannelReplyEntry(id = "r1", botId = "b1", replyId = "rep1", body = "old")),
            "updated message",
        )
        assertEquals(
            BotApprovalReplyAction.AnswerRequest(
                decision = "send",
                payload = mapOf("text" to "updated message"),
            ),
            replyAction,
        )

        // Decision -> revise with note
        val decAction = resolveBotApprovalReplyAction(
            ThreadRequest.Decision(DecisionEntry(id = "d1", prompt = "Pick one")),
            "add a third option",
        )
        assertEquals(
            BotApprovalReplyAction.AnswerRequest(
                decision = "revise",
                payload = mapOf("note" to "add a third option"),
            ),
            decAction,
        )

        // BotDelivery & BotTargetAccess -> send directly to Bot chat (never auto-discard delivery)
        assertEquals(
            BotApprovalReplyAction.SendToBotChat("add unit tests first"),
            resolveBotApprovalReplyAction(
                ThreadRequest.BotDelivery(BotDeliveryEntry(id = "del1", requestId = "req1", delivery = BotDelivery(summary = "ready"))),
                "add unit tests first",
            ),
        )
        assertEquals(
            BotApprovalReplyAction.SendToBotChat("read only please"),
            resolveBotApprovalReplyAction(
                ThreadRequest.BotTargetAccess(BotTargetAccessEntry(id = "acc1")),
                "read only please",
            ),
        )
    }

    @Test
    fun `requestDedupKey unifies escalated BotWorkRequest with work session Permission and deliveries`() {
        val perm = PendingPermission(
            requestId = "perm-shared-42",
            options = listOf(PendingPermission.Option(id = "allow", name = "Allow", kind = PermissionKind.ALLOW_ONCE)),
        )
        val directPerm = ThreadRequest.Permission(
            tool = ToolEntry(id = "tool-1", title = "bash", toolKind = ToolEntry.Kind.EXECUTE),
            permission = perm,
        )
        val escalatedWork = ThreadRequest.BotWorkRequest(
            BotWorkRequestEntry(id = "work-entry-9", toolTitle = "bash", permission = perm),
        )
        assertEquals(requestDedupKey(directPerm), requestDedupKey(escalatedWork))

        val deliveryFromChat = ThreadRequest.BotDelivery(
            BotDeliveryEntry(id = "chat-entry-1", requestId = "req-99", delivery = BotDelivery(summary = "done")),
        )
        val deliverySynthetic = ThreadRequest.BotDelivery(
            BotDeliveryEntry(id = "delivery_req-99", requestId = "req-99", delivery = BotDelivery(summary = "done")),
        )
        assertEquals(requestDedupKey(deliveryFromChat), requestDedupKey(deliverySynthetic))

        val chReplyA = ThreadRequest.BotChannelReply(
            BotChannelReplyEntry(id = "e1", botId = "b1", replyId = "reply-7", body = "hi"),
        )
        val chReplyB = ThreadRequest.BotChannelReply(
            BotChannelReplyEntry(id = "e2", botId = "b1", replyId = "reply-7", body = "hi"),
        )
        assertEquals(requestDedupKey(chReplyA), requestDedupKey(chReplyB))
    }

    @Test
    fun `synthesizeBotDeliveryRequest only creates concrete card for delivered requests awaiting action`() {
        val awaiting = BotRequest(
            id = "req-del-1",
            botId = "bot-dispatch",
            title = "Refactor login flow",
            projectName = "android",
            branch = "bot/login",
            status = BotRequestStatus.Delivered,
            delivery = BotDelivery(
                summary = "Updated auth flow",
            ),
        )
        val synthesized = synthesizeBotDeliveryRequest(awaiting)
        assertNotNull(synthesized)
        assertEquals("req-del-1", synthesized!!.entry.requestId)
        assertEquals("Refactor login flow", synthesized.entry.title)
        assertEquals("bot/login", synthesized.entry.branch)
        assertEquals("delivery:req-del-1", requestDedupKey(synthesized))

        // Already discarded/passed or still running -> must not synthesize a delivery card
        val discarded = awaiting.copy(
            delivery = awaiting.delivery?.copy(choice = BotDeliveryChoice.DISCARD),
        )
        assertNull(synthesizeBotDeliveryRequest(discarded))
        assertNull(synthesizeBotDeliveryRequest(awaiting.copy(status = BotRequestStatus.Running)))
    }

    @Test
    fun `dropSupersededPlaceholders drops Bot placeholder once concrete cards exist while keeping other placeholders`() {
        data class FakeRow(val id: String, val placeholder: Boolean, val botKey: String?)

        val rows = listOf(
            FakeRow("b1::pending", placeholder = true, botKey = "host1/bot1"),
            FakeRow("b1::req::perm-1", placeholder = false, botKey = "host1/bot1"),
            FakeRow("b1::req::perm-2", placeholder = false, botKey = "host1/bot1"),
            FakeRow("b2::pending", placeholder = true, botKey = "host1/bot2"),
            FakeRow("s1::pending", placeholder = true, botKey = null),
        )
        val kept = dropSupersededPlaceholders(
            items = rows,
            isPlaceholder = { it.placeholder },
            botKeyOf = { it.botKey },
        )
        assertEquals(
            listOf("b1::req::perm-1", "b1::req::perm-2", "b2::pending", "s1::pending"),
            kept.map { it.id },
        )
    }
}
