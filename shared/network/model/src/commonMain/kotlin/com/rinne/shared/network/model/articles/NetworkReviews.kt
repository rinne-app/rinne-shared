package com.rinne.shared.network.model.articles

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import com.rinne.shared.network.model.discussions.NetworkPassage
import kotlinx.serialization.Serializable

object ReviewMode {
    /** Names both ways, and published with the reviews. */
    const val Open = "open"

    /** The author doesn't learn who reviewed; the reviewers know the author. */
    const val SingleBlind = "single_blind"

    /** Neither side knows the other until the verdicts are final. */
    const val DoubleBlind = "double_blind"
}

object ReviewState {
    const val Asked = "asked"
    const val Accepted = "accepted"
    const val Declined = "declined"

    /** Handed in, on the version it names. */
    const val Written = "written"

    /** A new version waits for the reviewer's word on it. */
    const val ToConfirm = "to_confirm"

    /** The final verdict is there. */
    const val Settled = "settled"

    /** No answer in time: it doesn't count, and nothing is held against anyone. */
    const val Expired = "expired"
    const val Cancelled = "cancelled"
}

object Verdict {
    const val Accept = "accept"
    const val Minor = "minor"
    const val Major = "major"
    const val Reject = "reject"
}

/** How the author wants it reviewed. The mode can't change once a request is out. */
@Serializable
data class NetworkReviewPlan(
    val mode: String = ReviewMode.SingleBlind,
    val reviewerIds: List<String> = emptyList(),
    /** 7, 14, 21 or 28. */
    val days: Int = 14,
    /** What to look at. */
    val question: String = "",
)

/** `GET articles/reviewers?topics=&article=`: by level in the topics. */
@Serializable
data class NetworkReviewerSuggestion(
    val person: NetworkAgoraPerson,
    val headline: String = "",
    val reviews: Int = 0,
    val onTime: Int = 0,
    /** `each_other`, `co_author`, `same_community`, `declined`: why they can't be asked; `null` when they can. */
    val leftOut: String? = null,
)

/** One review from the request to its last word. What the mode hides is absent: [reviewer] is `null` and [reviewerLevel] stays. */
@Serializable
data class NetworkReview(
    val id: String,
    /** "Reviewer 1", in the order they were asked. */
    val number: Int,
    val article: NetworkAgoraItem? = null,
    val state: String,
    val mode: String,
    val reviewer: NetworkAgoraPerson? = null,
    val reviewerLevel: String? = null,
    /** Its writer put their name under it after it was published. */
    val isSigned: Boolean = false,
    val isMine: Boolean = false,
    /** The version it was written on, and the one the last word is about. */
    val version: Int,
    val finalVersion: Int? = null,
    val question: String = "",
    val askedAt: RinneTimestamp,
    val dueAt: RinneTimestamp,
    val writtenAt: RinneTimestamp? = null,
    /** `conflict`, `no_time`, `not_my_field`. */
    val declineReason: String? = null,
    val suggested: NetworkAgoraPerson? = null,
    val marks: NetworkReviewMarks? = null,
    val verdict: String? = null,
    val finalVerdict: String? = null,
    val text: String = "",
    val finalText: String = "",
    val points: List<NetworkReviewPoint> = emptyList(),
    /** The author's word on the whole. */
    val reply: String = "",
    val repliedAt: RinneTimestamp? = null,
    /** Only for the curators of the topic. */
    val curatorNote: String = "",
    /** What I, the author or an editor, gave it. */
    val myRating: NetworkReviewRating? = null,
    val wasReminded: Boolean = false,
)

/** 1–5 each; 0 while it isn't given. */
@Serializable
data class NetworkReviewMarks(val accuracy: Int = 0, val completeness: Int = 0, val sources: Int = 0, val clarity: Int = 0)

/** A remark on a passage. */
@Serializable
data class NetworkReviewPoint(
    val id: String,
    val passage: NetworkPassage? = null,
    val isMajor: Boolean = false,
    val text: String,
    val answer: String = "",
    /** After the next version: `true` settled, `false` not yet, `null` not said. */
    val isSettled: Boolean? = null,
)

/** `GET articles/{slug}/reviews`: the record under the article, and for its author the state of every request. */
@Serializable
data class NetworkReviewRecord(
    val reviews: List<NetworkReview>,
    /** The average of what was handed in. */
    val accuracy: Double? = null,
    val completeness: Double? = null,
    val sources: Double? = null,
    val clarity: Double? = null,
    /** The way to Reviewed: `draft`, `in_review`, `revisions`, `reviewed`, each with its day. */
    val steps: List<NetworkReviewStep> = emptyList(),
    val mode: String? = null,
    val canAskMore: Boolean = false,
)

@Serializable
data class NetworkReviewStep(val state: String, val at: RinneTimestamp, val version: Int? = null)

/** `GET reviews?role=reviewer|author&state=`: for the inbox and the panel. */
@Serializable
data class NetworkReviews(val reviews: List<NetworkReview>, val next: String? = null)

/** `POST articles/{slug}/reviews`: more reviewers, or a first review of a published article. */
@Serializable
data class NetworkAskReviewRequest(val plan: NetworkReviewPlan)

/** `POST reviews/{id}/answer`. */
@Serializable
data class NetworkAnswerReviewRequest(val accepts: Boolean, val reason: String = "", val suggestedId: String? = null)

/** `PUT reviews/{id}`: saved as one writes; `POST reviews/{id}/submit` hands it in. */
@Serializable
data class NetworkWriteReviewRequest(
    val marks: NetworkReviewMarks,
    val verdict: String? = null,
    val text: String = "",
    val points: List<NetworkReviewPoint> = emptyList(),
    val curatorNote: String = "",
    /** Hitomi may check a review, never write it: a client that let her answers `true` and is refused. */
    val isAssisted: Boolean = false,
)

/** `POST reviews/{id}/reply`: the author answers the remarks and the whole. */
@Serializable
data class NetworkReplyReviewRequest(val answers: Map<String, String> = emptyMap(), val reply: String = "")

/** `POST reviews/{id}/confirm`: the reviewer's last word on the new version. `more` asks for another one. */
@Serializable
data class NetworkConfirmReviewRequest(val verdict: String, val text: String = "", val settled: Map<String, Boolean> = emptyMap())

/** `PUT reviews/{id}/rating`: by an author or an editor of the community; the reviewer never sees who. 1–5 each. */
@Serializable
data class NetworkReviewRating(val helpful: Int, val fair: Int, val specific: Int, val onTime: Int)

/** `GET reviews/record/{person}`. */
@Serializable
data class NetworkReviewerRecord(val written: Int, val onTime: Int, val ratedHelpful: Int, val rated: Int, val declined: Int, val conflicts: Int)
