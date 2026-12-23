package com.rinne.shared.network.model.communities

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import com.rinne.shared.network.model.agora.NetworkAgoraTopicRef
import kotlinx.serialization.Serializable

object CommunityAccess {
    /** Anyone reads, follows and joins. */
    const val Open = "open"

    /** Anyone reads and follows; one asks to join. */
    const val Closed = "closed"

    /** Not seen from outside; one joins by invitation. */
    const val Private = "private"
}

/** What a member is there; several at once, except that there is one owner. Everyone with none of them is a member. */
object CommunityRole {
    const val Owner = "owner"

    /** Publishes in the community's name and edits what came out so. */
    const val Editor = "editor"

    /** Rules, reports, held posts, requests and invitations. */
    const val Moderator = "moderator"

    /** Reads articles before they come out. */
    const val Reviewer = "reviewer"
    const val Member = "member"
}

/** `GET communities/{slug}`. */
@Serializable
data class NetworkCommunity(
    val id: String,
    val slug: String,
    val name: String,
    val about: String = "",
    /** Two letters on a colour, `#rrggbb`, while there is no picture. */
    val initials: String,
    val colour: String,
    val imageId: String? = null,
    val access: String,
    val topics: List<NetworkAgoraTopicRef> = emptyList(),
    val members: Int = 0,
    val followers: Int = 0,
    /** By `AgoraKind`: articles, discussions, questions, events. */
    val counts: Map<String, Int> = emptyMap(),
    val rules: List<NetworkCommunityRule> = emptyList(),
    /** Asked of whoever wants to join. */
    val questions: List<String> = emptyList(),
    /** The owner, the editors and the reviewers. */
    val team: List<NetworkCommunityMember> = emptyList(),
    val settings: NetworkCommunitySettings = NetworkCommunitySettings(),
    val createdAt: RinneTimestamp,
    val isFollowed: Boolean = false,
    /** Empty for whoever isn't a member. */
    val myRoles: List<String> = emptyList(),
    val myRequest: NetworkJoinRequest? = null,
    val myInvitation: NetworkInvitation? = null,
    /** I can't write there until then; reading stays. */
    val bannedUntil: RinneTimestamp? = null,
    val isBannedForGood: Boolean = false,
    /** What waits for a moderator: requests and cases. Only for them. */
    val waiting: Int = 0,
    /** It closes that day; its owner can still change that. */
    val closesAt: RinneTimestamp? = null,
    val isClosed: Boolean = false,
    /** Who was asked to take it over, until when. Only for the owner and that person. */
    val handOver: NetworkHandOver? = null,
    val isDemo: Boolean = false,
)

@Serializable
data class NetworkCommunityRule(val title: String, val text: String = "")

@Serializable
data class NetworkCommunitySettings(
    /** `editors` or `members`. */
    val publishes: String = "editors",
    /** Reviews an article needs before it comes out in its name, 0–3. */
    val reviews: Int = 2,
    val membersPropose: Boolean = true,
    /** A `ReviewMode`. */
    val reviewMode: String = "single_blind",
    /** Bylined as the community, or as each author with the community beside. */
    val byline: String = "community",
    val holdsNewAccounts: Boolean = true,
    val holdsLinks: Boolean = true,
    /** The weight of reports at which something is hidden until a moderator decides, 2–20. */
    val hidesAt: Double = 4.0,
    /** Who writes in its discussions: `everyone` or `members`. */
    val discusses: String = "everyone",
)

@Serializable
data class NetworkCommunityMember(val person: NetworkAgoraPerson, val headline: String = "", val roles: List<String>, val joinedAt: RinneTimestamp, val addedBy: NetworkAgoraPerson? = null)

/** `GET communities/{id}/members?role=&q=&cursor=`. */
@Serializable
data class NetworkCommunityMembers(val members: List<NetworkCommunityMember>, val next: String? = null, val total: Int = 0, val byRole: Map<String, Int> = emptyMap())

/** `POST communities` and `PUT communities/{id}`. */
@Serializable
data class NetworkSaveCommunityRequest(
    /** Made by the client; the path's when it is changed. */
    val id: String,
    val name: String,
    val about: String,
    val initials: String = "",
    val colour: String = "",
    val imageId: String? = null,
    val access: String,
    val topicIds: List<String>,
    val rules: List<NetworkCommunityRule>,
    val questions: List<String> = emptyList(),
    val settings: NetworkCommunitySettings = NetworkCommunitySettings(),
    /** Invited at once, by role. Only when it is made. */
    val invites: List<NetworkInviteRequest> = emptyList(),
)

/** `POST communities/{id}/join`: at once in an open one, a request in a closed one; `DELETE` takes the request back. */
@Serializable
data class NetworkJoinCommunityRequest(val text: String = "", val answers: List<String> = emptyList(), val acceptsRules: Boolean = false, val linkToken: String? = null)

@Serializable
data class NetworkJoinRequest(
    val id: String,
    val person: NetworkAgoraPerson? = null,
    val headline: String = "",
    val text: String = "",
    val questions: List<String> = emptyList(),
    val answers: List<String> = emptyList(),
    val at: RinneTimestamp,
    /** `asked`, `approved`, `declined`. */
    val state: String = "asked",
    /** Why it was declined: always said. */
    val reason: String = "",
)

/** `GET communities/{id}/requests`, `GET communities/{id}/invitations`. */
@Serializable
data class NetworkJoinRequests(val requests: List<NetworkJoinRequest>, val next: String? = null)

/** `POST communities/{id}/requests/{request}/decision`. */
@Serializable
data class NetworkDecideJoinRequest(val approves: Boolean, val reason: String = "")

/** `POST communities/{id}/invitations`: valid for 30 days. Owners and editors are named by the owner only. */
@Serializable
data class NetworkInviteRequest(val personIds: List<String>, val role: String = CommunityRole.Member, val message: String = "")

@Serializable
data class NetworkInvitation(
    val id: String,
    val person: NetworkAgoraPerson? = null,
    val role: String,
    val by: NetworkAgoraPerson? = null,
    val message: String = "",
    val at: RinneTimestamp,
    val until: RinneTimestamp,
    /** `asked`, `accepted`, `declined`, `expired`, `revoked`. */
    val state: String = "asked",
)

@Serializable
data class NetworkInvitations(val invitations: List<NetworkInvitation>, val link: NetworkInviteLink? = null)

/** `POST communities/{id}/invite-link` makes a new one for 7 days, `DELETE` revokes it. It leads to a request, not in. */
@Serializable
data class NetworkInviteLink(val token: String, val until: RinneTimestamp)

/** `PUT communities/{id}/members/{person}`; `DELETE` removes them, with [NetworkCommunityReasonRequest]. */
@Serializable
data class NetworkMemberRolesRequest(val roles: List<String>)

@Serializable
data class NetworkCommunityReasonRequest(val reason: String)

/** `GET communities/{id}/leaving`: what leaving does, before one decides. */
@Serializable
data class NetworkLeaving(
    val roles: List<String>,
    /** Articles that stay the community's. */
    val articles: Int,
    /** Drafts shared with it that come back. */
    val drafts: Int,
    /** Coming events one hosts in its name: each needs someone else, or is cancelled. */
    val events: List<NetworkAgoraItem> = emptyList(),
    /** Who could host them. */
    val hosts: List<NetworkAgoraPerson> = emptyList(),
    /** The owner doesn't leave before handing it over or closing it. */
    val isOwner: Boolean = false,
)

/** `POST communities/{id}/leave`. [events]: who takes over which; those not named are cancelled. */
@Serializable
data class NetworkLeaveRequest(val events: Map<String, String> = emptyMap(), val unfollows: Boolean = false)

/** `POST communities/{id}/hand-over`, answered in the inbox within 14 days; `DELETE` takes it back. */
@Serializable
data class NetworkHandOverRequest(val personId: String, val message: String = "")

@Serializable
data class NetworkHandOver(val to: NetworkAgoraPerson, val until: RinneTimestamp, val message: String = "")

/** `POST communities/{id}/close`: in 30 days, everyone is told; `DELETE` keeps it open. [name] must be its name. */
@Serializable
data class NetworkCloseCommunityRequest(val name: String)
