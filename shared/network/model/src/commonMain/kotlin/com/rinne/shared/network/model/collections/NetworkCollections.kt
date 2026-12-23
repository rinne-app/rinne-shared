package com.rinne.shared.network.model.collections

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import com.rinne.shared.network.model.agora.NetworkAgoraTopicRef
import kotlinx.serialization.Serializable

object CuratorRole {
    /** Started it. */
    const val Owner = "owner"
    const val Publishes = "publishes"

    /** Changes the draft; another one publishes. */
    const val Suggests = "suggests"
}

/** `GET collections/{slug}`, `?version=` for an older one, `?draft=true` for its curators. A public reading list in an order. */
@Serializable
data class NetworkCollection(
    val id: String,
    val slug: String,
    val title: String,
    val intro: String = "",
    val topics: List<NetworkAgoraTopicRef> = emptyList(),
    val coverId: String? = null,
    val curators: List<NetworkCollectionCurator>,
    /** Kept by a community's editors. */
    val communityId: String? = null,
    val communityName: String? = null,
    val sections: List<NetworkCollectionSection>,
    /** 0 while it was never published. */
    val version: Int,
    val versionAt: RinneTimestamp? = null,
    val versionNote: String = "",
    val followers: Int = 0,
    val comments: Int = 0,
    val isFollowed: Boolean = false,
    /** [CuratorRole] of the reader, `null` for a reader. */
    val myRole: String? = null,
    /** What the draft changes against the published version; only for curators. */
    val unpublished: List<NetworkCollectionChange> = emptyList(),
    /** Grows with every change of the draft: a save on an older one answers `agora.outdated`. */
    val draftRevision: Int = 0,
    val isDemo: Boolean = false,
)

@Serializable
data class NetworkCollectionCurator(val person: NetworkAgoraPerson, val role: String, val isInvited: Boolean = false)

@Serializable
data class NetworkCollectionSection(val id: String, val title: String = "", val note: String = "", val items: List<NetworkCollectionItem> = emptyList())

/** A thing of Agora, or a [book] that isn't one. */
@Serializable
data class NetworkCollectionItem(
    val id: String,
    /** `null` too when what stood here is gone: [goneTitle] says what it was. */
    val item: NetworkAgoraItem? = null,
    val book: NetworkCollectionBook? = null,
    val goneTitle: String = "",
    /** The curator's word on it. */
    val note: String = "",
    val noteBy: NetworkAgoraPerson? = null,
    /** The version it came in. */
    val since: Int = 1,
)

@Serializable
data class NetworkCollectionBook(val title: String, val author: String = "", val isbn: String? = null, val year: Int? = null)

/** `GET collections/{slug}/versions`: newest first. */
@Serializable
data class NetworkCollectionVersions(val versions: List<NetworkCollectionVersion>)

@Serializable
data class NetworkCollectionVersion(val number: Int, val at: RinneTimestamp, val by: NetworkAgoraPerson? = null, val note: String, val changes: List<NetworkCollectionChange> = emptyList())

@Serializable
data class NetworkCollectionChange(
    /** `added`, `removed`, `moved`, `note`, `title`, `intro`, `section`. */
    val kind: String,
    val title: String = "",
    val by: NetworkAgoraPerson? = null,
    val at: RinneTimestamp? = null,
)

/** `POST collections`: a draft that only its curators see. */
@Serializable
data class NetworkNewCollectionRequest(
    val id: String,
    val title: String,
    val intro: String = "",
    val topicIds: List<String> = emptyList(),
    val communityId: String? = null,
    val sections: List<NetworkSaveSectionRequest> = emptyList(),
)

/** `PUT collections/{id}/draft`: the whole draft as it is now. */
@Serializable
data class NetworkSaveCollectionRequest(
    val revision: Int,
    val title: String,
    val intro: String = "",
    val topicIds: List<String> = emptyList(),
    val coverId: String? = null,
    val sections: List<NetworkSaveSectionRequest>,
)

@Serializable
data class NetworkSaveSectionRequest(val id: String, val title: String = "", val note: String = "", val items: List<NetworkSaveCollectionItemRequest> = emptyList())

@Serializable
data class NetworkSaveCollectionItemRequest(val id: String, val kind: String? = null, val itemId: String? = null, val book: NetworkCollectionBook? = null, val note: String = "")

/** `POST collections/{id}/items`: from the Save card, into the last section of the draft; [publishes] makes a version of it at once. */
@Serializable
data class NetworkAddToCollectionRequest(val id: String, val kind: String? = null, val itemId: String? = null, val book: NetworkCollectionBook? = null, val note: String = "", val publishes: Boolean = false)

/** `POST collections/{id}/publish`. The first version needs no note. */
@Serializable
data class NetworkPublishCollectionRequest(val revision: Int, val note: String = "")

/** `PUT collections/{id}/curators/{person}`: invites them or changes what they may do; `DELETE` takes them off, and is how one leaves. */
@Serializable
data class NetworkCuratorRequest(val role: String)

/** `GET collections`: the home. [mine] has drafts too. */
@Serializable
data class NetworkCollectionsHome(
    val following: List<NetworkFollowedCollection> = emptyList(),
    val mine: List<NetworkMyCollection> = emptyList(),
    val communities: List<NetworkMyCollection> = emptyList(),
    val inTopics: List<NetworkAgoraItem> = emptyList(),
)

/** [new]: items that came since the reader opened it last. */
@Serializable
data class NetworkFollowedCollection(val item: NetworkAgoraItem, val new: Int = 0)

@Serializable
data class NetworkMyCollection(
    val id: String,
    val slug: String,
    val title: String,
    val version: Int,
    val items: Int,
    val followers: Int,
    val hasUnpublished: Boolean = false,
    val curators: List<NetworkAgoraPerson> = emptyList(),
    val role: String = CuratorRole.Owner,
    val communityName: String? = null,
    /** With `?holds=<kind>:<id>`: whether it has that thing already. */
    val holds: Boolean = false,
)
