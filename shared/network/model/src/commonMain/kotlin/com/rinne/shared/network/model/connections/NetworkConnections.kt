package com.rinne.shared.network.model.connections

import com.rinne.libraries.date.time.core.RinneTimestamp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

// Connected apps: the management API under `/api/v1/connections` (user JWT, online only; connections
// are account settings, not synced content). Design: rinne-kmp-redesigned/docs/design/mcp.md, §8–§9.

/** How a connection was made. */
@Serializable
enum class ConnectionKind {
    /** A personal access token created on the Mac (Claude Code, scripts). */
    @SerialName("pat") Pat,

    /** An OAuth client (a connector in claude.ai or Claude Desktop) the user consented to. */
    @SerialName("oauth") OAuth,
}

/**
 * A connected app. `GET /api/v1/connections` lists them ([NetworkConnections]); revoked ones are
 * not listed.
 *
 * @property name given by the user (a token) or the OAuth client's name.
 * @property lastUsedAt the last `/mcp` request (updated at most once a minute); `null` = never used.
 * @property expiresAt when a token connection's token stops working (`null`: it doesn't expire, or an
 * OAuth connection, whose tokens are refreshed).
 */
@Serializable
data class NetworkConnection(
    val id: String,
    val name: String,
    val kind: ConnectionKind,
    val createdAt: RinneTimestamp,
    val lastUsedAt: RinneTimestamp? = null,
    val access: ConnectionAccess,
    val expiresAt: RinneTimestamp? = null,
)

/** `GET /api/v1/connections` — newest first. */
@Serializable
data class NetworkConnections(val connections: List<NetworkConnection>)

/**
 * `POST /api/v1/connections/tokens` — a new connection with a personal access token.
 *
 * @property expiresInDays the token's lifetime, `null` = it doesn't expire.
 */
@Serializable
data class NetworkCreateTokenRequest(
    val name: String,
    val access: ConnectionAccess,
    val expiresInDays: Int? = null,
) {
    companion object {
        const val NameMaxLength = 100
    }
}

/**
 * The answer to [NetworkCreateTokenRequest].
 *
 * @property token the personal access token (`rinne_pat_…`). It is shown this once: the server keeps
 * only its hash.
 */
@Serializable
data class NetworkCreatedToken(
    val connection: NetworkConnection,
    val token: String,
)

/**
 * `PATCH /api/v1/connections/{id}` — the fields to change; `null` leaves one as it is. [access]
 * replaces the whole access. Answers the changed [NetworkConnection].
 * `DELETE /api/v1/connections/{id}` revokes the connection and all its tokens (`204`).
 */
@Serializable
data class NetworkUpdateConnectionRequest(
    val name: String? = null,
    val access: ConnectionAccess? = null,
)

/** What an AI client's change did to an entity. */
@Serializable
enum class ActivityAction {
    @SerialName("create") Create,
    @SerialName("update") Update,
    @SerialName("move") Move,
    @SerialName("delete") Delete,
}

/**
 * One change an AI client made through a connection (`mcp_activity`).
 *
 * @property tool the MCP tool that made it, e.g. `note_update`.
 * @property entityType the changed entity's sync type, e.g. `note`.
 * @property before the changed fields' previous values, keyed by their sync field names (`null` for a
 * create; the whole entity for a delete).
 * @property after the fields' new values (`null` for a delete).
 * @property resultVersion the entity's version after the change.
 * @property undoneAt when the user undid it; `null` = not undone. Undoing an undo is not offered.
 */
@Serializable
data class NetworkConnectionActivity(
    val id: String,
    val connectionId: String,
    val at: RinneTimestamp,
    val tool: String,
    val entityType: String,
    val entityId: String,
    val action: ActivityAction,
    val before: JsonObject? = null,
    val after: JsonObject? = null,
    val resultVersion: Long,
    val undoneAt: RinneTimestamp? = null,
)

/**
 * `GET /api/v1/connections/{id}/activity?cursor=` — one page, newest first. Entries are kept 90 days.
 *
 * @property cursor send it back as `cursor` for the next (older) page; `null` = no more.
 */
@Serializable
data class NetworkConnectionActivityPage(
    val entries: List<NetworkConnectionActivity>,
    val cursor: String? = null,
)

/**
 * The `409` body of `POST /api/v1/connections/activity/{activityId}/undo` when the entry's fields
 * changed after its [NetworkConnectionActivity.resultVersion]: the Mac asks "Changed since — undo
 * anyway?" and retries with `force=true`. A successful undo answers the entry with its `undoneAt` set.
 *
 * It has the `code` and `message` of a `NetworkApiError`, so a client that reads every error body as
 * one still sees the [Code].
 *
 * @property changes the entry's fields that changed since.
 * @property deleted the entity was deleted since.
 */
@Serializable
data class NetworkUndoConflict(
    val code: String,
    val message: String,
    val entityType: String,
    val entityId: String,
    val changes: List<NetworkUndoConflictChange> = emptyList(),
    val deleted: Boolean = false,
) {
    companion object {
        const val Code = "connections.undo_conflict"
    }
}

/**
 * A field of an activity entry that changed after the AI client's change.
 *
 * @property field the sync field name, e.g. `title`.
 * @property undoValue what the undo writes back (the entry's `before`; absent for a create's undo).
 * @property changeValue what the AI client wrote (the entry's `after`).
 * @property currentValue the field's value now.
 */
@Serializable
data class NetworkUndoConflictChange(
    val field: String,
    val undoValue: JsonElement? = null,
    val changeValue: JsonElement? = null,
    val currentValue: JsonElement? = null,
)

/**
 * The stable `code` of an MCP tool error (a `tools/call` result with `isError: true`). Design §6.
 */
object McpToolErrorCodes {
    /** Missing, deleted, or outside the containers the connection may see (its existence isn't revealed). */
    const val NotFound = "not_found"

    /** The connection's access doesn't allow it: a level too low, or a container it may not write to. */
    const val Forbidden = "forbidden"

    /** Invalid fields: the message names them. */
    const val Validation = "validation"

    /** The fields changed since `base_version`: the error carries the current values; read again. */
    const val Conflict = "conflict"

    /** More than the connection's tool calls per minute. */
    const val RateLimited = "rate_limited"

    val All: List<String> = listOf(NotFound, Forbidden, Validation, Conflict, RateLimited)
}
