package com.rinne.shared.network.model.communities

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import com.rinne.shared.network.model.agora.NetworkAgoraTopicRef
import kotlinx.serialization.Serializable

object EventState {
    /** Only its host sees it. */
    const val Draft = "draft"
    const val Coming = "coming"
    const val Cancelled = "cancelled"
    const val Over = "over"
}

object GoingState {
    const val Going = "going"
    const val CantGo = "cant_go"
    const val Waiting = "waiting"

    /** A place came free and is kept for two hours. */
    const val Offered = "offered"
}

/** `GET events/{slug}`: one meeting. Those that repeat share [seriesId]. */
@Serializable
data class NetworkEvent(
    val id: String,
    val slug: String,
    val title: String,
    /** Markdown. */
    val about: String = "",
    val topics: List<NetworkAgoraTopicRef> = emptyList(),
    val host: NetworkAgoraPerson,
    val communityId: String? = null,
    val communityName: String? = null,
    val startsAt: RinneTimestamp,
    val endsAt: RinneTimestamp,
    /** The host's, an IANA name: shown when the reader's differs. */
    val timeZone: String,
    val isOnline: Boolean,
    /** For those who go, from 10 minutes before the start. */
    val link: String? = null,
    /** For those who go; [city] is for everyone. */
    val place: String? = null,
    val city: String = "",
    val images: List<String> = emptyList(),
    /** Under [startsAt] in minutes. */
    val agenda: List<NetworkAgendaLine> = emptyList(),
    val materials: List<NetworkEventMaterial> = emptyList(),
    val capacity: Int? = null,
    val going: Int = 0,
    val waiting: Int = 0,
    /** Up to twelve, those I follow first, and how many of those there are. */
    val people: List<NetworkAgoraPerson> = emptyList(),
    val followedGoing: Int = 0,
    /** `everyone` or `members`. */
    val audience: String = "everyone",
    val state: String = EventState.Coming,
    val cancelReason: String = "",
    val myState: String? = null,
    /** In the waiting list, from 1. */
    val myPlace: Int? = null,
    val offeredUntil: RinneTimestamp? = null,
    val seriesId: String? = null,
    /** "Evening 2 of 4". */
    val seriesNumber: Int? = null,
    val seriesCount: Int? = null,
    val series: List<NetworkEventMeeting> = emptyList(),
    val comments: Int = 0,
    /** Afterwards: a recording, shared notes. */
    val recording: String? = null,
    val canEdit: Boolean = false,
    val isDemo: Boolean = false,
)

@Serializable
data class NetworkEventMeeting(val slug: String, val title: String, val startsAt: RinneTimestamp, val state: String)

@Serializable
data class NetworkAgendaLine(val minute: Int, val title: String, val text: String = "")

/** A thing of Agora, at the version it was attached at, or a book. */
@Serializable
data class NetworkEventMaterial(val item: NetworkAgoraItem? = null, val version: Int? = null, val title: String = "", val author: String = "", val isbn: String? = null)

/** `POST events`, `PUT events/{id}`. */
@Serializable
data class NetworkSaveEventRequest(
    val id: String,
    val title: String,
    val about: String = "",
    val topicIds: List<String>,
    val communityId: String? = null,
    val startsAt: RinneTimestamp,
    val endsAt: RinneTimestamp,
    val timeZone: String,
    val isOnline: Boolean,
    val link: String? = null,
    val place: String? = null,
    val city: String = "",
    val images: List<String> = emptyList(),
    val agenda: List<NetworkAgendaLine> = emptyList(),
    val materials: List<NetworkSaveMaterialRequest> = emptyList(),
    val capacity: Int? = null,
    val audience: String = "everyone",
    /** The other meetings of a series; only when it is made. */
    val more: List<NetworkMeetingRequest> = emptyList(),
    val isDraft: Boolean = false,
    /** Of a series: this one, or this and those after it. */
    val changesFollowing: Boolean = false,
)

@Serializable
data class NetworkMeetingRequest(val id: String, val startsAt: RinneTimestamp, val endsAt: RinneTimestamp, val title: String = "", val agenda: List<NetworkAgendaLine> = emptyList())

@Serializable
data class NetworkSaveMaterialRequest(val kind: String? = null, val itemId: String? = null, val version: Int? = null, val title: String = "", val author: String = "", val isbn: String? = null)

/** `PUT events/{id}/going`: `going`, `cant_go`; when it is full, `going` waits. `DELETE` forgets the answer. [note] is for the host. */
@Serializable
data class NetworkGoingRequest(val state: String, val note: String = "")

/** `POST events/{id}/cancel`. */
@Serializable
data class NetworkCancelEventRequest(val reason: String, val cancelsFollowing: Boolean = false)

/** `PUT events/{id}/recording`; `PUT events/{id}/host`. */
@Serializable
data class NetworkEventRecordingRequest(val address: String?)

@Serializable
data class NetworkEventHostRequest(val personId: String)

/** `GET events/{id}/people?state=&cursor=`: for the host everyone with their notes, for others those who go. */
@Serializable
data class NetworkEventPeople(val people: List<NetworkEventPerson>, val next: String? = null)

@Serializable
data class NetworkEventPerson(val person: NetworkAgoraPerson, val state: String, val note: String = "", val at: RinneTimestamp)
