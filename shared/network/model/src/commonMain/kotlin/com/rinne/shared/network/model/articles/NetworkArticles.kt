package com.rinne.shared.network.model.articles

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import com.rinne.shared.network.model.agora.NetworkAgoraTopicRef
import com.rinne.shared.network.model.encyclopedia.NetworkSource
import kotlinx.serialization.Serializable

/** Where an article stands: the word of its tag. */
object ArticleState {
    /** Out, and nobody has reviewed it. */
    const val Published = "published"
    const val InReview = "in_review"

    /** A reviewer asks for changes; it waits for the next version. */
    const val Revisions = "revisions"

    /** Both final verdicts are Accept. */
    const val Reviewed = "reviewed"
    const val Corrected = "corrected"

    /** Its author took it out of Agora: the address keeps the title and the reason. */
    const val Withdrawn = "withdrawn"

    /** The work was wrong: the text stays, under a notice. */
    const val Retracted = "retracted"
}

object ArticleAudience {
    const val Everyone = "everyone"

    /** Of the community it came out in the name of. */
    const val Members = "members"

    /** Those who are named. */
    const val Chosen = "chosen"
}

/** The roles of CRediT, by their short names. */
object ContributorRole {
    val All: List<String> = listOf(
        "conceptualization", "data_curation", "formal_analysis", "funding", "investigation", "methodology", "administration",
        "resources", "software", "supervision", "validation", "visualization", "writing", "editing",
    )
}

@Serializable
data class NetworkArticleAuthor(
    val person: NetworkAgoraPerson,
    val roles: List<String> = emptyList(),
    /** `accepted`, `invited` or `declined`; readers get only the accepted. */
    val state: String = "accepted",
)

/** What an article says at one version. [body] is Markdown; `[1](rinne://source/1)` cites, `![…](rinne://image/<id>)` is a picture. */
@Serializable
data class NetworkArticleContent(
    val title: String,
    /** One or two sentences: under the title and in lists. */
    val summary: String = "",
    val body: String,
    val sources: List<NetworkSource> = emptyList(),
    val coverId: String? = null,
    /** What stays in every crop of the cover, 0–1 from the left and the top. */
    val coverX: Double = 0.5,
    val coverY: Double = 0.5,
    /** ISO 639. */
    val language: String = "en",
)

/** `GET articles/{slug}`. Withdrawn, it has only the title, the authors and [notice]. */
@Serializable
data class NetworkArticle(
    val id: String,
    val slug: String,
    val state: String,
    val content: NetworkArticleContent,
    val version: NetworkArticleVersion,
    /** The latest one's number: more than [version]'s in an old version. */
    val latest: Int,
    val firstAt: RinneTimestamp,
    val authors: List<NetworkArticleAuthor>,
    val contributionNote: String = "",
    val communityId: String? = null,
    val communityName: String? = null,
    val topics: List<NetworkAgoraTopicRef> = emptyList(),
    val audience: String = ArticleAudience.Everyone,
    val licence: String = "CC BY 4.0",
    val minutes: Int = 0,
    val cited: Int = 0,
    val reads: Int = 0,
    val saves: Int = 0,
    val reviews: Int = 0,
    val comments: Int = 0,
    /** Correction, withdrawal or retraction, the latest. */
    val notice: NetworkArticleNotice? = null,
    /** Languages it can be read in besides its own. */
    val translations: List<NetworkTranslationInfo> = emptyList(),
    /** Hitomi wrote some of the published text. */
    val isAssisted: Boolean = false,
    val isSaved: Boolean = false,
    /** One of its authors reads it. */
    val isMine: Boolean = false,
    /** The note it is a version of; only for the author whose note it is. */
    val noteId: String? = null,
    /** May retract it: an editor of its community. */
    val canRetract: Boolean = false,
    val isDemo: Boolean = false,
)

@Serializable
data class NetworkArticleVersion(
    val number: Int,
    val at: RinneTimestamp,
    /** What changed, in a line for readers. */
    val note: String = "",
    val isMinor: Boolean = false,
    val added: Int = 0,
    val removed: Int = 0,
    val state: String = ArticleState.Published,
    /** Works that cite this version. */
    val cited: Int = 0,
    val reads: Int = 0,
)

/** `GET articles/{slug}/versions`: newest first. The text of one is `GET articles/{slug}?version=`. */
@Serializable
data class NetworkArticleVersions(val versions: List<NetworkArticleVersion>)

@Serializable
data class NetworkArticleNotice(
    /** `corrected`, `withdrawn` or `retracted`. */
    val kind: String,
    val at: RinneTimestamp,
    val by: NetworkAgoraPerson? = null,
    /** The community whose editors retracted it. */
    val communityName: String? = null,
    val reason: String,
    val fromVersion: Int? = null,
    val toVersion: Int? = null,
)

/** `GET articles/{slug}/cited`: what cites it, `NetworkAgoraItems`; `GET articles/{slug}/related` too. */

/** A note on its way to Agora: all four steps, kept on the server so that it can be shared and finished on another device. */
@Serializable
data class NetworkArticleDraft(
    /** Made by the client. */
    val id: String,
    val noteId: String,
    /** The article it becomes a version of; `null` for a new one. */
    val articleId: String? = null,
    val content: NetworkArticleContent,
    /** 1 cover, 2 topics, 3 review, 4 preview. */
    val step: Int = 1,
    val communityId: String? = null,
    val topicIds: List<String> = emptyList(),
    val audience: String = ArticleAudience.Everyone,
    val audienceIds: List<String> = emptyList(),
    val licence: String = "CC BY 4.0",
    val authors: List<NetworkArticleAuthor> = emptyList(),
    val contributionNote: String = "",
    val isAssisted: Boolean = false,
    val review: NetworkReviewPlan? = null,
    val share: NetworkDraftShare? = null,
    /** What stops it from going out, by [DraftProblem]; the server says it. */
    val problems: List<NetworkDraftProblem> = emptyList(),
    val updatedAt: RinneTimestamp,
)

object DraftProblem {
    const val NoTitle = "no_title"
    const val NoTopics = "no_topics"
    const val NoSummary = "no_summary"

    /** [NetworkDraftProblem.detail] is the picture's id. */
    const val PictureRights = "picture_rights"
    const val PictureAlt = "picture_alt"

    /** An address of the Desk is still in the text: `detail` is the address. */
    const val PrivateLink = "private_link"
    const val AuthorsWaiting = "authors_waiting"

    /** Fewer than two reviewers were chosen for a review. */
    const val Reviewers = "reviewers"
}

@Serializable
data class NetworkDraftProblem(val kind: String, val detail: String = "")

/** `PUT articles/drafts/{id}`: makes it or changes it. Only the author whose note it is; co-authors change the text through the shared draft. */
@Serializable
data class NetworkSaveDraftRequest(
    val noteId: String,
    val articleId: String? = null,
    val content: NetworkArticleContent,
    val step: Int = 1,
    val communityId: String? = null,
    val topicIds: List<String> = emptyList(),
    val audience: String = ArticleAudience.Everyone,
    val audienceIds: List<String> = emptyList(),
    val licence: String = "CC BY 4.0",
    /** In the order of the byline, the writer among them. New ones are invited. */
    val authors: List<NetworkAuthorRequest> = emptyList(),
    val contributionNote: String = "",
    val isAssisted: Boolean = false,
    val review: NetworkReviewPlan? = null,
)

@Serializable
data class NetworkAuthorRequest(val personId: String, val roles: List<String> = emptyList())

/** `POST articles/drafts/{id}/publish` → [NetworkArticle]. A version after the first needs [note]. */
@Serializable
data class NetworkPublishRequest(
    val note: String = "",
    val isMinor: Boolean = false,
    /** It corrects a mistake: a dated notice stands over the text. [note] is the notice. */
    val isCorrection: Boolean = false,
    /** The reviewers of the version before confirm this one within 14 days. */
    val asksSameReviewers: Boolean = false,
    val tellsFollowers: Boolean = true,
    /** The version the draft was made after; another one there answers `agora.outdated`. */
    val base: Int = 0,
)

/** `POST articles/{slug}/withdraw` and `…/retract`. */
@Serializable
data class NetworkArticleReasonRequest(val reason: String)

/** Who sees a draft before it is out. They see the text as it was when it was shared last. */
@Serializable
data class NetworkDraftShare(
    val people: List<NetworkDraftReader> = emptyList(),
    /** The end of the link's address; `null` without a link. */
    val linkToken: String? = null,
    val linkUntil: RinneTimestamp? = null,
    val linkCanComment: Boolean = false,
    val sharedAt: RinneTimestamp? = null,
    /** The text here is newer than what they see. */
    val isBehind: Boolean = false,
    val openComments: Int = 0,
)

@Serializable
data class NetworkDraftReader(val person: NetworkAgoraPerson, val canComment: Boolean, val openedAt: RinneTimestamp? = null, val comments: Int = 0)

/** `PUT articles/drafts/{id}/share`. `DELETE` stops it; `POST …/share/update` shows them the text as it is now. */
@Serializable
data class NetworkShareDraftRequest(
    val people: List<NetworkShareWithRequest> = emptyList(),
    val hasLink: Boolean = false,
    val linkUntil: RinneTimestamp? = null,
    val linkCanComment: Boolean = false,
)

@Serializable
data class NetworkShareWithRequest(val personId: String, val canComment: Boolean)

/** `GET articles/shared/{token or draft id}`: what a reader of a draft sees. Its comments are the thread of `draft`. */
@Serializable
data class NetworkSharedDraft(val id: String, val content: NetworkArticleContent, val author: NetworkAgoraPerson, val sharedAt: RinneTimestamp, val canComment: Boolean)

@Serializable
data class NetworkTranslationInfo(val language: String, val by: NetworkAgoraPerson? = null, val isChecked: Boolean, val version: Int)

/** `GET, PUT articles/{slug}/translations/{language}`. [isChecked]: a person read it against the original; without it, it is Hitomi's draft. */
@Serializable
data class NetworkTranslation(val info: NetworkTranslationInfo, val title: String, val summary: String = "", val body: String)

@Serializable
data class NetworkSaveTranslationRequest(val version: Int, val title: String, val summary: String = "", val body: String, val isChecked: Boolean)

/** `POST articles/{slug}/read`: once a reading, when it ends. */
@Serializable
data class NetworkReadingRequest(
    val version: Int,
    /** How far they came, 0–1. */
    val share: Double,
    /** `feed`, `topic`, `page`, `search`, `collection`, `link`. */
    val from: String,
)

/** `GET articles/stats?days=30|84|0`: only one's own. */
@Serializable
data class NetworkAuthorStats(
    val reads: NetworkStat,
    /** In percent. */
    val readThrough: NetworkStat,
    val citations: NetworkStat,
    val followers: NetworkStat,
    val saves: NetworkStat,
    /** Reads by week, the oldest first. */
    val weeks: List<NetworkWeekStat> = emptyList(),
    val articles: List<NetworkArticleStat> = emptyList(),
    /** By [NetworkReadingRequest.from], in percent. */
    val from: Map<String, Int> = emptyMap(),
)

/** [change] against the same time before, in the number's own units; `null` for all time. */
@Serializable
data class NetworkStat(val value: Int, val change: Int? = null)

@Serializable
data class NetworkWeekStat(val from: RinneTimestamp, val reads: Int)

@Serializable
data class NetworkArticleStat(val item: NetworkAgoraItem, val reads: Int, val readThrough: Int, val cited: Int, val saves: Int)

/** `GET articles/mine`: what I publish and what is on its way, the latest changed first. */
@Serializable
data class NetworkMyArticles(val articles: List<NetworkAgoraItem>, val drafts: List<NetworkArticleDraft>, val shared: List<NetworkSharedDraft> = emptyList())

/** `GET articles/notes/{noteId}`: what a note of mine became in Agora and what is on its way; [requests] are its reviews as its author may see them. */
@Serializable
data class NetworkNoteInAgora(val article: NetworkArticle? = null, val draft: NetworkArticleDraft? = null, val requests: List<NetworkReview> = emptyList())
