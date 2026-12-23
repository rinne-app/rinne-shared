package com.rinne.shared.network.model.agora

import com.rinne.libraries.date.time.core.RinneTimestamp
import kotlinx.serialization.Serializable

/** What can stand in Agora: the `kind` of every item, link, thread and report there. */
object AgoraKind {
    const val Page = "page"
    const val Article = "article"
    const val Collection = "collection"
    const val Community = "community"
    const val Event = "event"
    const val Question = "question"
    const val Discussion = "discussion"
    const val Person = "person"
    const val Topic = "topic"
}

/** The step of the one ladder a person stands on in a topic. The word is shown in lists, the number in the profile. */
object AgoraLevel {
    const val New = "new"
    const val Reader = "reader"
    const val Contributor = "contributor"
    const val Trusted = "trusted"
    const val Scholar = "scholar"
}

/** A person as they stand beside what they did. */
@Serializable
data class NetworkAgoraPerson(
    val id: String,
    val name: String,
    /** The highest of their levels in the topics of what they stand beside; `null` where no topic is meant. */
    val level: String? = null,
    /** A made-up person of the demo data. */
    val isDemo: Boolean = false,
    val imageId: String? = null,
)

@Serializable
data class NetworkAgoraTopic(
    val id: String,
    /** The lasting name in addresses. */
    val slug: String,
    val name: String,
    val about: String = "",
    /** The wider topic it belongs to; `null` for the three domains. */
    val parentId: String? = null,
    val isFollowed: Boolean = false,
    val followers: Int = 0,
    /** Live items by [AgoraKind], those of narrower topics included. */
    val counts: Map<String, Int> = emptyMap(),
)

/**
 * Anything of Agora in a list: the one row, card and mini of every screen. [id] with [kind] names it for good;
 * [slug] is its readable address where it has one.
 */
@Serializable
data class NetworkAgoraItem(
    val kind: String,
    val id: String,
    val title: String,
    val slug: String? = null,
    val summary: String = "",
    val topics: List<NetworkAgoraTopicRef> = emptyList(),
    val author: NetworkAgoraPerson? = null,
    /** In whose name it came out, when not only its author's. */
    val communityId: String? = null,
    val communityName: String? = null,
    val imageId: String? = null,
    /** `reviewed`, `in_review`, `published`, `corrected`… : what the state's tag says. */
    val state: String? = null,
    /** What the kind counts: `version`, `minutes`, `cited`, `items`, `members`, `followers`, `replies`, `votes`. */
    val numbers: Map<String, Long> = emptyMap(),
    val createdAt: RinneTimestamp,
    val updatedAt: RinneTimestamp,
    /** Of an event. */
    val startsAt: RinneTimestamp? = null,
    val isDemo: Boolean = false,
)

@Serializable
data class NetworkAgoraTopicRef(val id: String, val slug: String, val name: String)

/** Names one thing of Agora: `POST agora/items/lookup` takes a list of them, at most 100. */
@Serializable
data class NetworkAgoraRef(val kind: String, val id: String)

/** A page of anything, newest or best first; [next] is the `cursor` of the page after it, `null` on the last. */
@Serializable
data class NetworkAgoraItems(val items: List<NetworkAgoraItem>, val next: String? = null, val total: Int? = null)

/** `GET agora/feed`: what those one follows did, by time and nothing else. [reason] says why it is here. */
@Serializable
data class NetworkFeedEntry(
    val id: String,
    /** `published`, `updated`, `added`, `asked`, `announced`, `reviewed`. */
    val verb: String,
    val item: NetworkAgoraItem,
    val actor: NetworkAgoraPerson? = null,
    val at: RinneTimestamp,
    /** What changed, in the words of whoever did it. */
    val note: String = "",
    val reason: NetworkFeedReason,
)

/** One follows this: [kind] is `topic`, `person`, `community`, `collection` or `page` (watched). */
@Serializable
data class NetworkFeedReason(val kind: String, val id: String, val name: String)

@Serializable
data class NetworkFeedPage(
    val entries: List<NetworkFeedEntry>,
    val next: String? = null,
    /** With `topics` given: how many newer entries of the other topics one follows were left out, by topic. */
    val elsewhere: Map<String, Int> = emptyMap(),
)

/** `GET agora/me`: what the panel shows. [profile] is `null` until a public name is chosen; till then one only reads. */
@Serializable
data class NetworkAgoraMe(
    val profile: NetworkAgoraProfile? = null,
    val topics: List<NetworkAgoraTopic> = emptyList(),
    val people: List<NetworkAgoraPerson> = emptyList(),
    val communities: List<NetworkAgoraItem> = emptyList(),
    val watched: List<NetworkAgoraItem> = emptyList(),
    /** Unread in the inbox. */
    val unread: Int = 0,
    /** Looks after all of Agora: its moderator and a curator of every topic. */
    val isStaff: Boolean = false,
)

@Serializable
data class NetworkAgoraProfile(
    val id: String,
    val name: String,
    val headline: String = "",
    val about: String = "",
    val affiliation: String = "",
    /** The encyclopedia's page of the affiliation. */
    val affiliationSlug: String? = null,
    val orcid: String? = null,
    val isVerified: Boolean = false,
    val imageId: String? = null,
    /** `everyone`, `signed_in` or `hidden`. */
    val visibility: String = AgoraVisibility.Everyone,
    val joinedAt: RinneTimestamp,
    val levels: List<NetworkTopicLevel> = emptyList(),
    val followers: Int = 0,
    val following: Int = 0,
    val counts: Map<String, Int> = emptyMap(),
    val isFollowed: Boolean = false,
    val isMuted: Boolean = false,
    val isBlocked: Boolean = false,
    val isMe: Boolean = false,
    val isDemo: Boolean = false,
)

object AgoraVisibility {
    const val Everyone = "everyone"
    const val SignedIn = "signed_in"
    const val Hidden = "hidden"
}

@Serializable
data class NetworkTopicLevel(
    val topic: NetworkAgoraTopicRef,
    val level: String,
    /** 0–100. */
    val points: Int,
    /** Given by the Agora team, not earned: shown so. */
    val isSeeded: Boolean = false,
    /** A curator of the topic's pages. */
    val isCurator: Boolean = false,
)

/** `PUT agora/me/profile`: makes the public profile or changes it. */
@Serializable
data class NetworkSaveProfileRequest(
    val name: String,
    val headline: String = "",
    val about: String = "",
    val affiliation: String = "",
    val affiliationSlug: String? = null,
    val orcid: String? = null,
    val visibility: String = AgoraVisibility.Everyone,
    /** The rules of Agora were read and accepted; asked for once. */
    val acceptsRules: Boolean = false,
)

/** `PUT` and `DELETE agora/follows/{kind}/{id}` answer with nothing; [ids] of `POST agora/follows` are followed at once. */
@Serializable
data class NetworkFollowRequest(val kind: String, val ids: List<String>)

/** `GET agora/hidden`: whom one muted and blocked, the latest first. They aren't told. */
@Serializable
data class NetworkHiddenPeople(val muted: List<NetworkAgoraPerson>, val blocked: List<NetworkAgoraPerson>)

/** One line of the inbox. [section] is `asked`, `mentions`, `replies` or `updates`. */
@Serializable
data class NetworkInboxEntry(
    val id: String,
    val section: String,
    /** What happened, by name: the client has the words (`edit_accepted`, `review_asked`…). */
    val what: String,
    val item: NetworkAgoraItem? = null,
    val actor: NetworkAgoraPerson? = null,
    val text: String = "",
    /** Where a click leads, `rinne://…`. */
    val address: String? = null,
    val at: RinneTimestamp,
    val dueAt: RinneTimestamp? = null,
    val isRead: Boolean = false,
    /** What can be answered here: `accept`, `decline`. Empty when it was answered. */
    val actions: List<String> = emptyList(),
    /** What was answered. */
    val answer: String? = null,
)

@Serializable
data class NetworkInboxPage(val entries: List<NetworkInboxEntry>, val next: String? = null, val unread: Map<String, Int> = emptyMap())

/** `POST agora/inbox/read`. Without [ids], everything up to now. */
@Serializable
data class NetworkReadInboxRequest(val ids: List<String> = emptyList())

/** `POST agora/inbox/{id}/answer`. */
@Serializable
data class NetworkAnswerInboxRequest(val action: String, val reason: String = "")

/** `GET` and `PUT agora/me/settings`. */
@Serializable
data class NetworkAgoraSettings(
    /** By section of the inbox: `mac`, `mail`. The inbox itself always has everything. */
    val notify: Map<String, List<String>> = emptyMap(),
    /** Minutes from midnight in the user's own time; `null` = none. */
    val quietFrom: Int? = null,
    val quietTo: Int? = null,
    /** Who may begin a conversation: `everyone`, `following`, `nobody`. */
    val messagesFrom: String = "following",
)

/** What stands under a picture. [address] is where the picture itself is, for a while. */
@Serializable
data class NetworkAgoraImage(
    val id: String,
    val address: String,
    val width: Int,
    val height: Int,
    val caption: String = "",
    val alt: String = "",
    val credit: String = "",
    val licence: String = "",
    val licenceUrl: String? = null,
    val sourceUrl: String? = null,
)

/** `POST agora/images`: then `PUT` the bytes to [NetworkImageUpload.address], then `POST agora/images/{id}/confirm`. */
@Serializable
data class NetworkNewImageRequest(
    val size: Long,
    val contentType: String,
    val width: Int,
    val height: Int,
    val caption: String = "",
    val alt: String = "",
    val credit: String = "",
    val licence: String = "",
    val sourceUrl: String? = null,
)

@Serializable
data class NetworkImageUpload(val id: String, val address: String, val headers: Map<String, String> = emptyMap())

object AgoraErrorCodes {
    const val NotFound = "agora.not_found"
    /** A public name comes first. */
    const val ProfileNeeded = "agora.profile_needed"
    const val NameTaken = "agora.name_taken"
    const val RulesNotAccepted = "agora.rules_not_accepted"
    /** The level or the role isn't enough. */
    const val NotAllowed = "agora.not_allowed"
    /** It has changed meanwhile: read it again. */
    const val Outdated = "agora.outdated"
    /** Stopped by a moderator for a time. */
    const val Restricted = "agora.restricted"
    /** The picture isn't in the bucket as it was declared: put its bytes there first. */
    const val NotUploaded = "agora.not_uploaded"
    const val StorageUnavailable = "agora.storage_unavailable"
}
