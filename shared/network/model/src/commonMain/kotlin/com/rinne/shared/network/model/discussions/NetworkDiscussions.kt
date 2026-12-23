package com.rinne.shared.network.model.discussions

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import kotlinx.serialization.Serializable

/** What a thread is. All have one shape: a beginning, replies to it, and replies to those, one level deep. */
object ThreadKind {
    /** What is said under an article, a collection or an event. One per thing, without a title or a text of its own. */
    const val Comments = "comments"

    /** About a page of the encyclopedia, in its Talk. */
    const val Talk = "talk"

    /** In a topic or a community. An item of Agora. */
    const val Discussion = "discussion"

    /** Asked in a topic or a community. An item of Agora; its replies are answers and have no replies. */
    const val Question = "question"
}

object ThreadState {
    const val Open = "open"
    const val Resolved = "resolved"

    /** Nobody writes in it any more; it is read. */
    const val Closed = "closed"
}

/** The passage a thread or a reply is about. */
@Serializable
data class NetworkPassage(
    /** The words as they stood, at most 500 characters. */
    val quote: String = "",
    /** The heading they are under; empty in the lead. */
    val section: String = "",
    /** The paragraph's number from 1, of [version]; `null` when only the section is meant. */
    val paragraph: Int? = null,
    val version: Int? = null,
)

@Serializable
data class NetworkThread(
    val id: String,
    val kind: String,
    /** What it is about: an article, a page, a topic, a community, an event, a collection. */
    val subject: NetworkAgoraItem? = null,
    val title: String = "",
    /** Markdown: links, bold, italic, quotes and lists. A person is `[Name](rinne://person/<id>)`. */
    val body: String = "",
    val passage: NetworkPassage? = null,
    val author: NetworkAgoraPerson? = null,
    val at: RinneTimestamp,
    val editedAt: RinneTimestamp? = null,
    val state: String = ThreadState.Open,
    /** Who resolved or closed it, and why. */
    val endedBy: NetworkAgoraPerson? = null,
    val endedReason: String = "",
    /** The sum of the votes' weights, and what I gave. */
    val votes: Double = 0.0,
    val isVoted: Boolean = false,
    val replies: Int = 0,
    val people: Int = 0,
    val lastAt: RinneTimestamp,
    /** The latest three who wrote. */
    val lastPeople: List<NetworkAgoraPerson> = emptyList(),
    val isPinned: Boolean = false,
    /** New replies come to my inbox. */
    val isFollowed: Boolean = false,
    /** The held or accepted edit of the page that is talked about here. */
    val editId: String? = null,
    val editState: String? = null,
    /** Of a question: the answers with the two marks. */
    val acceptedId: String? = null,
    val communityAnswerId: String? = null,
    /** Waits: links of a new account, or reports. Only its author and the moderators get it. */
    val isHeld: Boolean = false,
    val can: NetworkThreadRights = NetworkThreadRights(),
    val isDemo: Boolean = false,
)

/** What the reader may do in a thread. */
@Serializable
data class NetworkThreadRights(
    val reply: Boolean = false,
    /** Change the title and the text, for its author. */
    val edit: Boolean = false,
    /** Resolve and open again. */
    val resolve: Boolean = false,
    /** Hide replies, close, pin. */
    val moderate: Boolean = false,
    /** Accept an answer. */
    val accept: Boolean = false,
    /** Mark one as the community's answer. */
    val answerForCommunity: Boolean = false,
)

@Serializable
data class NetworkThreads(val threads: List<NetworkThread>, val next: String? = null, val open: Int = 0, val resolved: Int = 0)

@Serializable
data class NetworkPost(
    val id: String,
    /** The reply it answers; `null` for a reply to the thread itself. */
    val parentId: String? = null,
    val author: NetworkAgoraPerson? = null,
    val body: String = "",
    val passage: NetworkPassage? = null,
    val at: RinneTimestamp,
    val editedAt: RinneTimestamp? = null,
    val votes: Double = 0.0,
    val isVoted: Boolean = false,
    val isMine: Boolean = false,
    /** Taken back or hidden: its place stays while it has replies. [body] is empty; [goneReason] says why it was hidden. */
    val isGone: Boolean = false,
    val goneReason: String = "",
    val isHeld: Boolean = false,
    /** Hitomi wrote the first draft. */
    val isAssisted: Boolean = false,
    /** Oldest first, all of them. */
    val replies: List<NetworkPost> = emptyList(),
)

/** `GET discussions/threads/{id}` and `GET discussions/of/{kind}/{id}`: the thread and a page of its replies. */
@Serializable
data class NetworkThreadPage(val thread: NetworkThread, val posts: List<NetworkPost>, val next: String? = null)

/** `POST discussions/threads`. [kind] is `talk`, `discussion` or `question`; the thread of comments makes itself. */
@Serializable
data class NetworkNewThreadRequest(
    /** Made by the client, so that a request sent twice makes one thread. */
    val id: String,
    val kind: String,
    /** An `AgoraKind` and the id of what it is about. */
    val subjectKind: String,
    val subjectId: String,
    val title: String,
    val body: String,
    val passage: NetworkPassage? = null,
    val editId: String? = null,
)

/** `PUT discussions/threads/{id}`: its author changes it. */
@Serializable
data class NetworkEditThreadRequest(val title: String, val body: String)

/** `POST discussions/threads/{id}/posts` and `POST discussions/of/{kind}/{id}/posts`. */
@Serializable
data class NetworkNewPostRequest(
    val id: String,
    val body: String,
    val parentId: String? = null,
    val passage: NetworkPassage? = null,
    val isAssisted: Boolean = false,
)

/** `PUT discussions/posts/{id}`. */
@Serializable
data class NetworkEditPostRequest(val body: String)

/** `POST discussions/threads/{id}/state`. [state] is a [ThreadState]. */
@Serializable
data class NetworkThreadStateRequest(val state: String, val reason: String = "")

/** `POST discussions/posts/{id}/hide`: a moderator, always with a reason. `DELETE …/hide` shows it again. */
@Serializable
data class NetworkHidePostRequest(val reason: String)

/** `PUT discussions/threads/{id}/marks`: `null` takes the mark away; what isn't one's to set must stay as it is. */
@Serializable
data class NetworkAnswerMarksRequest(val acceptedId: String? = null, val communityAnswerId: String? = null)
