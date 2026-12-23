package com.rinne.shared.network.model.moderation

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import kotlinx.serialization.Serializable

/** What can be reported besides the kinds of Agora. */
object ReportedKind {
    const val Post = "post"
    const val Thread = "thread"
    const val Review = "review"
    const val Message = "message"
    const val Person = "person"
}

object ReportReason {
    const val Spam = "spam"
    const val Harassment = "harassment"
    const val Misinformation = "misinformation"
    const val Copyright = "copyright"
    const val Other = "other"

    // Illegal: these go to the moderators of Agora at once.
    const val Threat = "threat"
    const val HarmToChild = "harm_to_child"
    const val CopiedWork = "copied_work"
    const val PrivateData = "private_data"
    const val OtherIllegal = "other_illegal"
    val Illegal: Set<String> = setOf(Threat, HarmToChild, CopiedWork, PrivateData, OtherIllegal)
}

/** `POST moderation/reports`. The reporter is never named to anyone but moderators. */
@Serializable
data class NetworkReportRequest(
    val id: String,
    val kind: String,
    val targetId: String,
    val reason: String,
    val text: String = "",
    /** Of a copied work: the reporter owns the rights or acts for the owner. */
    val ownsRights: Boolean = false,
    val mutes: Boolean = false,
    val blocks: Boolean = false,
)

/** `GET moderation/reports`: mine, with what came of them. */
@Serializable
data class NetworkMyReports(val reports: List<NetworkMyReport>, val next: String? = null)

@Serializable
data class NetworkMyReport(val id: String, val reason: String, val at: RinneTimestamp, val subject: NetworkCaseSubject, val isClosed: Boolean, /** What was done, a [CaseDecision]. */ val outcome: String? = null, val decidedAt: RinneTimestamp? = null)

/** What a case is about, as it stood when it was reported. */
@Serializable
data class NetworkCaseSubject(
    val kind: String,
    val id: String,
    val title: String = "",
    val text: String = "",
    val author: NetworkAgoraPerson? = null,
    /** What it stands under. */
    val on: NetworkAgoraItem? = null,
    val address: String? = null,
    val communityId: String? = null,
    val communityName: String? = null,
)

object CaseKind {
    const val Reports = "reports"

    /** Held by the rule about links and new accounts. */
    const val Held = "held"
    const val Appeal = "appeal"
    const val Illegal = "illegal"
}

object CaseDecision {
    /** Nothing wrong: it is shown again. */
    const val Keep = "keep"
    const val Remove = "remove"

    /** With a restriction of its author for [NetworkDecideCaseRequest.days]. */
    const val RemoveAndBan = "remove_and_ban"

    /** Hidden until its author answers, at most 7 days. */
    const val HideForNow = "hide_for_now"

    // Of an appeal.
    const val Uphold = "uphold"
    const val LiftBan = "lift_ban"
    const val Restore = "restore"
}

/** `GET moderation/cases?community=&kind=&state=open|decided&cursor=`. Without a community: those of Agora's own moderators. */
@Serializable
data class NetworkCases(val cases: List<NetworkCase>, val next: String? = null, val open: Map<String, Int> = emptyMap(), val decided: Int = 0)

@Serializable
data class NetworkCase(
    val id: String,
    val kind: String,
    val subject: NetworkCaseSubject,
    val at: RinneTimestamp,
    val dueAt: RinneTimestamp? = null,
    /** The sum of the reports' weights and the limit at which the thing was hidden. */
    val weight: Double = 0.0,
    val limit: Double = 4.0,
    val isHidden: Boolean = false,
    val reports: List<NetworkCaseReport> = emptyList(),
    /** Several reports came from people who move together: `NetworkCaseReport.group`. */
    val hasGroup: Boolean = false,
    /** Earlier decisions against the same author, and how long they have been here. */
    val earlier: Int = 0,
    val authorSince: RinneTimestamp? = null,
    /** Of an appeal: the decision it is about and the author's words. */
    val appeal: NetworkAppeal? = null,
    val first: NetworkCaseOutcome? = null,
    val outcome: NetworkCaseOutcome? = null,
    /** Why it came to Agora's moderators: `illegal`, `nobody_free`, `not_in_community`. */
    val passedOn: String? = null,
    /** `false` for whoever reported it, decided before, is its author or said they know them. */
    val canDecide: Boolean = false,
)

@Serializable
data class NetworkCaseReport(val person: NetworkAgoraPerson, val reason: String, val text: String = "", val weight: Double, val at: RinneTimestamp, /** The same number: the same circle. */ val group: Int? = null)

@Serializable
data class NetworkCaseOutcome(
    val decision: String,
    val reason: String,
    /** The number of the rule from 1, and its words; of the community, or of Agora. */
    val rule: Int? = null,
    val ruleText: String = "",
    val until: RinneTimestamp? = null,
    val isForGood: Boolean = false,
    /** Only for moderators. */
    val by: NetworkAgoraPerson? = null,
    val at: RinneTimestamp,
)

/** `POST moderation/cases/{id}/decision`. */
@Serializable
data class NetworkDecideCaseRequest(val decision: String, val reason: String, val rule: Int? = null, /** 0 = for good. */ val days: Int? = null)

/** `POST moderation/cases/{id}/recuse`: I know them; someone else decides. */

/** `GET moderation/decisions/{id}`: the author's side of a decision. */
@Serializable
data class NetworkDecision(
    val id: String,
    val subject: NetworkCaseSubject,
    val outcome: NetworkCaseOutcome,
    /** After how many reports; who reported isn't said. */
    val reports: Int = 0,
    val appealUntil: RinneTimestamp? = null,
    val appeal: NetworkAppeal? = null,
)

/** `POST moderation/decisions/{id}/appeal`: once. [asks] is `lift_ban` or `restore`. */
@Serializable
data class NetworkAppealRequest(val asks: String, val text: String)

@Serializable
data class NetworkAppeal(val asks: String, val text: String, val at: RinneTimestamp, val dueAt: RinneTimestamp, val answer: NetworkCaseOutcome? = null)

/** `GET communities/{id}/bans`; `PUT communities/{id}/bans/{person}`, `DELETE` lifts it. */
@Serializable
data class NetworkBans(val bans: List<NetworkBan>, val next: String? = null)

@Serializable
data class NetworkBan(val person: NetworkAgoraPerson, val reason: String, val rule: Int? = null, val by: NetworkAgoraPerson? = null, val at: RinneTimestamp, val until: RinneTimestamp? = null, val isAppealed: Boolean = false)

@Serializable
data class NetworkBanRequest(val reason: String, val rule: Int? = null, val days: Int? = null)

object ModerationErrorCodes {
    /** An account under 14 days doesn't report. */
    const val AccountTooNew = "moderation.account_too_new"
    const val AlreadyDecided = "moderation.already_decided"

    /** One who took part doesn't decide. */
    const val TookPart = "moderation.took_part"
    const val AppealClosed = "moderation.appeal_closed"
}
