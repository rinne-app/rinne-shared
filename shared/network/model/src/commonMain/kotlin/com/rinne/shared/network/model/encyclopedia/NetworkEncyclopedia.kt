package com.rinne.shared.network.model.encyclopedia

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraImage
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import com.rinne.shared.network.model.agora.NetworkAgoraTopicRef
import kotlinx.serialization.Serializable

/** What a page is about: decides its facts, its colour on the map and in the graph. */
object PageKind {
    const val Country = "country"
    const val Person = "person"
    const val Event = "event"
    const val Place = "place"
    const val Institution = "institution"
    const val Work = "work"
    const val Idea = "idea"

    val All: List<String> = listOf(Country, Person, Event, Place, Institution, Work, Idea)
}

/**
 * A page's text is Rinne's Markdown (headings, lists, quotes, bold, italic, links) with addresses of its own:
 * `[Plato](rinne://page/plato)` leads to a page, `[3](rinne://source/3)` cites the source numbered 3,
 * `[source?](rinne://source/0)` marks a claim that has none, `![caption](rinne://image/<id>)` on a line is a picture.
 * [sources], [facts] and [moments] are parts of a version as the text is, and are edited with it.
 */
@Serializable
data class NetworkPageContent(
    val title: String,
    /** The name in its own language. */
    val nativeName: String = "",
    /** One or two sentences: lists and cards show it. */
    val summary: String,
    val body: String,
    val sources: List<NetworkSource> = emptyList(),
    val facts: List<NetworkFact> = emptyList(),
    val moments: List<NetworkMoment> = emptyList(),
    val place: NetworkPlace? = null,
    val imageId: String? = null,
)

/** One numbered source. */
@Serializable
data class NetworkSource(
    val number: Int,
    /** `book`, `article`, `site` or `other`. */
    val kind: String = "other",
    /** As it is cited: author, title, year, pages. */
    val text: String,
    val url: String? = null,
    val doi: String? = null,
    val isbn: String? = null,
)

/** A line of the card beside the text. */
@Serializable
data class NetworkFact(val name: String, val values: List<NetworkFactValue>)

/** [slug] when the encyclopedia has a page of it. */
@Serializable
data class NetworkFactValue(val text: String, val slug: String? = null)

/**
 * A dated statement of the page, a point of its timeline. Years before our era are negative, and there is no year 0:
 * 384 BC is -384. [to] of a stretch; [isAbout] when the date isn't certain.
 */
@Serializable
data class NetworkMoment(
    val from: Int,
    val to: Int? = null,
    /** Within the year [from], when known. */
    val month: Int? = null,
    val day: Int? = null,
    val isAbout: Boolean = false,
    val title: String,
    val text: String = "",
    /** `life`, `work`, `place`, `after`, `event`, `rule`: the lane it is drawn in. */
    val lane: String = "event",
    val place: String = "",
    /** Pages it names. */
    val slugs: List<String> = emptyList(),
    /** The number of its source on the page. */
    val source: Int? = null,
)

/** Where a page is on the map. For a person or an event, a place it is known for. */
@Serializable
data class NetworkPlace(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    /** The years it is shown in; `null` = open. */
    val from: Int? = null,
    val to: Int? = null,
)

/** Where a page's first text came from, named on it for as long as the licence asks. */
@Serializable
data class NetworkOrigin(
    /** "Wikipedia". */
    val name: String,
    val title: String,
    /** The very revision that was taken. */
    val url: String,
    val licence: String,
    val licenceUrl: String,
    /** What was changed, in a sentence. */
    val changes: String,
    val takenAt: RinneTimestamp,
)

/** `GET encyclopedia/pages/{slug}`. An address that was merged answers with the page it is part of now, and [mergedFrom]. */
@Serializable
data class NetworkPage(
    val id: String,
    val slug: String,
    val kind: String,
    val topics: List<NetworkAgoraTopicRef>,
    val version: NetworkPageVersion,
    val content: NetworkPageContent,
    val image: NetworkAgoraImage? = null,
    /** Pictures that stand in the text. */
    val images: List<NetworkAgoraImage> = emptyList(),
    val origin: NetworkOrigin? = null,
    val rating: NetworkPageRating = NetworkPageRating(),
    val authors: List<NetworkPageAuthor> = emptyList(),
    val authorCount: Int = 0,
    val curators: List<NetworkAgoraPerson> = emptyList(),
    val minutes: Int = 1,
    /** `talk`: open threads. `held`: edits waiting. `versions`, `sources`, `linksIn`, `linksOut`, `watchers`. */
    val counts: Map<String, Int> = emptyMap(),
    /** What the reader may do. */
    val mine: NetworkPageMine = NetworkPageMine(),
    val mergedFrom: NetworkMergedFrom? = null,
    /** Where it stands in the handbooks that have it. */
    val handbooks: List<NetworkPlaceInHandbook> = emptyList(),
)

@Serializable
data class NetworkMergedFrom(val slug: String, val title: String, val at: RinneTimestamp, val by: NetworkAgoraPerson? = null, val reason: String = "", val versions: Int = 0)

@Serializable
data class NetworkPageAuthor(val person: NetworkAgoraPerson, /** 0–100, of the words that stand now. */ val share: Int)

@Serializable
data class NetworkPageMine(
    val isWatched: Boolean = false,
    /** An edit goes live at once; otherwise it is held for a curator. */
    val publishes: Boolean = false,
    val isCurator: Boolean = false,
    /** The level in the page's topics, and its weight in ratings. */
    val level: String = "new",
    val weight: Double = 1.0,
    val rating: NetworkMyRating? = null,
    /** One's own edit that waits, if there is one. */
    val heldEditId: String? = null,
)

@Serializable
data class NetworkPageVersion(
    val id: String,
    val number: Int,
    val author: NetworkAgoraPerson? = null,
    val at: RinneTimestamp,
    val note: String = "",
    /** Headings of the sections it changed. */
    val sections: List<String> = emptyList(),
    val added: Int = 0,
    val removed: Int = 0,
    /** `live` (published at once), `accepted` (was held), `imported`, `merged`, `restored`. */
    val how: String,
    val checkedBy: NetworkAgoraPerson? = null,
    val checkedAt: RinneTimestamp? = null,
    /** Undone by this later version. */
    val revertedBy: Int? = null,
    val restoredFrom: Int? = null,
    val isMinor: Boolean = false,
)

/** `GET encyclopedia/pages/{slug}/versions`: newest first, held edits before them. */
@Serializable
data class NetworkPageHistory(val versions: List<NetworkPageVersion>, val held: List<NetworkEdit> = emptyList(), val next: Int? = null)

/** `GET encyclopedia/pages/{slug}/versions/{number}`. */
@Serializable
data class NetworkPageAt(val version: NetworkPageVersion, val content: NetworkPageContent)

/** Votes weighed by level, on each criterion 1–5; `null` until somebody rated. */
@Serializable
data class NetworkPageRating(
    val votes: Int = 0,
    val accuracy: Double? = null,
    val completeness: Double? = null,
    val sources: Double? = null,
    val clarity: Double? = null,
    /** Votes made on an earlier version. */
    val onEarlier: Int = 0,
)

@Serializable
data class NetworkMyRating(val version: Int, val accuracy: Int, val completeness: Int, val sources: Int, val clarity: Int, val reason: String)

/** `PUT encyclopedia/pages/{slug}/rating`. */
@Serializable
data class NetworkRateRequest(val version: Int, val accuracy: Int, val completeness: Int, val sources: Int, val clarity: Int, val reason: String)

@Serializable
data class NetworkRatings(val rating: NetworkPageRating, val votes: List<NetworkRatingVote>)

@Serializable
data class NetworkRatingVote(val person: NetworkAgoraPerson, val rating: NetworkMyRating, val weight: Double, val at: RinneTimestamp)

/**
 * `POST encyclopedia/pages/{slug}/edits`, and `PUT encyclopedia/edits/{id}` for one's own held edit. [base] is the
 * version it was written on; when a newer one is live the answer is `agora.outdated`, unless [content] was made on it.
 */
@Serializable
data class NetworkEditRequest(val base: Int, val content: NetworkPageContent, val note: String, val isMinor: Boolean = false, val threadId: String? = null)

/** `POST encyclopedia/pages`. [reason]: why it is a page of its own; it opens the page's Talk. */
@Serializable
data class NetworkNewPageRequest(val kind: String, val topicIds: List<String>, val content: NetworkPageContent, val reason: String)

/** Exactly one of them: it is live, or it waits. */
@Serializable
data class NetworkEditResult(val page: NetworkPage? = null, val edit: NetworkEdit? = null)

@Serializable
data class NetworkEdit(
    val id: String,
    val page: NetworkAgoraItem? = null,
    val title: String,
    /** `null` for a new page. */
    val base: Int? = null,
    val author: NetworkAgoraPerson,
    val at: RinneTimestamp,
    val note: String = "",
    val sections: List<String> = emptyList(),
    val added: Int = 0,
    val removed: Int = 0,
    /** `held`, `sources_asked`, `accepted`, `declined`, `withdrawn`. */
    val state: String,
    /** The curator's words, the rule, and who said it. */
    val answer: String = "",
    val rule: String? = null,
    val decidedBy: NetworkAgoraPerson? = null,
    val decidedAt: RinneTimestamp? = null,
    /** The version it became. */
    val version: Int? = null,
    /** What the server noticed: `new_account`, `claims_without_source`, `unknown_site`, `removes_text`, `outdated`. With how many. */
    val flags: Map<String, Int> = emptyMap(),
    val threadId: String? = null,
)

/** `GET encyclopedia/edits/{id}`: to its author and to those who may decide. [before] is `null` for a new page. */
@Serializable
data class NetworkEditDetail(
    val edit: NetworkEdit,
    val content: NetworkPageContent,
    val before: NetworkPageContent? = null,
    val kind: String,
    val topics: List<NetworkAgoraTopicRef>,
    /** Their edits here so far: `accepted`, `declined`. */
    val authorHistory: Map<String, Int> = emptyMap(),
    /** Existing pages close to a new one. */
    val similar: List<NetworkAgoraItem> = emptyList(),
    val mayDecide: Boolean = false,
)

/** `POST encyclopedia/edits/{id}/decision`: `accept`, `ask_sources` or `decline`; the last two say why and by which rule. */
@Serializable
data class NetworkDecideEditRequest(val decision: String, val text: String = "", val rule: String? = null)

@Serializable
data class NetworkEdits(val edits: List<NetworkEdit>, val next: String? = null, val counts: Map<String, Int> = emptyMap())

/** `POST encyclopedia/pages/{slug}/restore`: a new version with the words of [version]. */
@Serializable
data class NetworkRestoreRequest(val version: Int, val reason: String)

/** `GET encyclopedia`: the front page. */
@Serializable
data class NetworkEncyclopediaHome(
    val pages: Int,
    val curators: Int,
    val changedToday: Int,
    val recommended: List<NetworkRecommendedPage>,
    val ofTheWeek: NetworkAgoraItem? = null,
    val changed: List<NetworkChangedPage>,
    val watched: List<NetworkAgoraItem>,
    /** Held edits the reader may decide on. */
    val toReview: Int,
    val needSources: Int,
    val requested: Int,
    val topics: List<NetworkTopicPages>,
)

/** [because]: a page one watches or a topic one follows, by name. */
@Serializable
data class NetworkRecommendedPage(val page: NetworkAgoraItem, val because: String, val rating: NetworkPageRating = NetworkPageRating())

@Serializable
data class NetworkChangedPage(val page: NetworkAgoraItem, val version: NetworkPageVersion)

/** `GET encyclopedia/recent`: the last changed first, each page once. */
@Serializable
data class NetworkChangedPages(val pages: List<NetworkChangedPage>, val next: String? = null)

@Serializable
data class NetworkTopicPages(val topic: NetworkAgoraTopicRef, val pages: Int)

/** `GET encyclopedia/pages/{slug}/graph?depth=`. The first node is the page itself. Without a slug, the whole of a topic. */
@Serializable
data class NetworkPageGraph(val nodes: List<NetworkGraphNode>, val links: List<NetworkGraphLink>, val total: Int)

@Serializable
data class NetworkGraphNode(
    val slug: String,
    val title: String,
    val kind: String,
    val imageId: String? = null,
    val linksIn: Int = 0,
    val linksOut: Int = 0,
    val years: String = "",
    val topic: String = "",
)

/** Indexes into the nodes. [tie] is how the first is tied to the second ("student of"), empty for a link in the text. */
@Serializable
data class NetworkGraphLink(val from: Int, val to: Int, val tie: String = "")

/** `GET encyclopedia/map`: every page that has a place, light enough to be filtered where it is shown. */
@Serializable
data class NetworkPageMap(val points: List<NetworkMapPoint>)

@Serializable
data class NetworkMapPoint(
    val slug: String,
    val title: String,
    val kind: String,
    val place: String,
    val latitude: Double,
    val longitude: Double,
    val from: Int? = null,
    val to: Int? = null,
    val imageId: String? = null,
    val summary: String = "",
    val topics: List<String> = emptyList(),
)

/** Lives and events beside a page's own, for its timeline: `GET encyclopedia/pages/{slug}/beside`. */
@Serializable
data class NetworkBeside(val pages: List<NetworkSpan>)

@Serializable
data class NetworkSpan(val slug: String, val title: String, val kind: String, val from: Int, val to: Int? = null, val summary: String = "", val moments: List<NetworkMoment> = emptyList())

/** A proposal to make one page a part of another. */
@Serializable
data class NetworkMerge(
    val id: String,
    val from: NetworkAgoraItem,
    val into: NetworkAgoraItem,
    val section: String = "",
    val by: NetworkAgoraPerson,
    val reason: String,
    val at: RinneTimestamp,
    val until: RinneTimestamp,
    /** `open`, `merged`, `declined`. */
    val state: String,
    val support: Double = 0.0,
    val oppose: Double = 0.0,
    val votes: List<NetworkMergeVote> = emptyList(),
    val mayDecide: Boolean = false,
    val threadId: String? = null,
)

@Serializable
data class NetworkMergeVote(val person: NetworkAgoraPerson, val isFor: Boolean, val text: String = "", val at: RinneTimestamp)

@Serializable
data class NetworkProposeMergeRequest(val from: String, val into: String, val section: String = "", val reason: String)

@Serializable
data class NetworkVoteMergeRequest(val isFor: Boolean, val text: String = "")

/** [content]: the page it goes into, with what is kept of the other. */
@Serializable
data class NetworkDecideMergeRequest(val merge: Boolean, val text: String, val content: NetworkPageContent? = null, val base: Int? = null)

/** What stands between a person and looking after a topic. `GET encyclopedia/topics/{slug}/curators`. */
@Serializable
data class NetworkCurators(
    val topic: NetworkAgoraTopicRef,
    val curators: List<NetworkAgoraPerson>,
    val pages: Int,
    val isTrusted: Boolean,
    val acceptedEdits: Int,
    val neededEdits: Int,
    val hasNoWarnings: Boolean,
    val vouchers: List<NetworkAgoraPerson>,
    val neededVouchers: Int,
    val offer: NetworkCuratorOffer? = null,
    /** Offers a curator of the topic may vouch for or decide on. */
    val offers: List<NetworkCuratorOffer> = emptyList(),
    val isCurator: Boolean = false,
)

@Serializable
data class NetworkCuratorOffer(
    val id: String,
    val person: NetworkAgoraPerson,
    val reason: String,
    val at: RinneTimestamp,
    val until: RinneTimestamp,
    /** `open`, `accepted`, `declined`. */
    val state: String,
    val vouchers: List<NetworkAgoraPerson> = emptyList(),
)

@Serializable
data class NetworkOfferCuratorRequest(val reason: String)

/** A claim that has no source: `GET encyclopedia/unsourced`. */
@Serializable
data class NetworkUnsourced(val page: NetworkAgoraItem, val claims: List<NetworkUnsourcedClaim>)

@Serializable
data class NetworkUnsourcedClaim(val text: String, val section: String, val since: Int)

@Serializable
data class NetworkUnsourcedPages(val pages: List<NetworkUnsourced>, val next: String? = null, val total: Int = 0)

/** Titles readers asked for that have no page: `GET encyclopedia/requested`. */
@Serializable
data class NetworkRequestedPage(val id: String, val title: String, val asked: Int, val isMine: Boolean = false)

@Serializable
data class NetworkRequestedPages(val pages: List<NetworkRequestedPage>)

@Serializable
data class NetworkRequestPageRequest(val title: String)

/** The rules an answer names. The client has their words. */
object EncyclopediaRule {
    const val Sources = "sources"
    const val Neutral = "neutral"
    const val Copied = "copied"
    const val OwnSubject = "own_subject"
    const val Relevant = "relevant"
    const val Unexplained = "unexplained"

    val All: List<String> = listOf(Sources, Neutral, Copied, OwnSubject, Relevant, Unexplained)
}
