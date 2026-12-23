package com.rinne.shared.network.model.messages

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.agora.NetworkAgoraItem
import com.rinne.shared.network.model.agora.NetworkAgoraPerson
import com.rinne.shared.network.model.agora.NetworkAgoraRef
import kotlinx.serialization.Serializable

/** Two people who write to each other. There is one conversation for a pair; [id] is its. */
@Serializable
data class NetworkConversation(
    val id: String,
    val person: NetworkAgoraPerson,
    val last: NetworkMessage? = null,
    val unread: Int = 0,
    /** The other one has blocked me, or lets only some write: what was written is still read. */
    val canWrite: Boolean = true,
)

@Serializable
data class NetworkConversations(val conversations: List<NetworkConversation>, val next: String? = null, val unread: Int = 0)

@Serializable
data class NetworkMessage(
    val id: String,
    val isMine: Boolean,
    val body: String,
    val at: RinneTimestamp,
    /** What was cited in it. */
    val item: NetworkAgoraItem? = null,
    /** Read by the other one; only of mine. */
    val isRead: Boolean = false,
    /** Its writer took it back: [body] is empty. */
    val isGone: Boolean = false,
)

/** `GET messages/{person}`: newest first; `cursor` goes back in time, `after` gives what came since a message. */
@Serializable
data class NetworkMessages(val conversation: NetworkConversation, val messages: List<NetworkMessage>, val next: String? = null)

/** `POST messages/{person}`. The first one begins the conversation. */
@Serializable
data class NetworkNewMessageRequest(val id: String, val body: String, val item: NetworkAgoraRef? = null)

object MessagesErrorCodes {
    /** They let only some people write to them, or have blocked me. It isn't said which. */
    const val NotAccepted = "messages.not_accepted"

    /** An account under 14 days doesn't begin a conversation. */
    const val AccountTooNew = "messages.account_too_new"
}
