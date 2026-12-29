package com.rinne.shared.network.model.auth

import com.rinne.libraries.date.time.core.RinneTimestamp
import kotlinx.serialization.Serializable

/** `POST /api/v1/auth/register` */
@Serializable
data class NetworkRegisterRequest(
    val email: String,
    /** Unique; 3–30 characters of `a-z`, `0-9`, `_` and `.` (stored lowercase). `auth.nickname_taken` if used. */
    val nickname: String,
    val password: String,
    /** As [NetworkLoginRequest.deviceName]. */
    val deviceName: String? = null,
)

/** `POST /api/v1/auth/login` */
@Serializable
data class NetworkLoginRequest(
    val email: String,
    val password: String,
    /** What the person calls the device, shown in their list of sessions. At most [NetworkSession.MaxDeviceName] characters; the rest is cut. */
    val deviceName: String? = null,
)

/** `POST /api/v1/auth/refresh` and `POST /api/v1/auth/logout` */
@Serializable
data class NetworkRefreshTokenRequest(
    val refreshToken: String,
    /** The device's name now, when it has one; `null` keeps what the session has. */
    val deviceName: String? = null,
)

/**
 * Issued by register, login and refresh. Send [accessToken] as `Authorization: Bearer <token>`;
 * exchange [refreshToken] for a new pair once the access token expires. Every refresh rotates the
 * refresh token, so the old one stops working.
 */
@Serializable
data class NetworkAuthSession(
    val user: NetworkUser,
    val accessToken: String,
    val accessTokenExpiresAt: RinneTimestamp,
    val refreshToken: String,
    val refreshTokenExpiresAt: RinneTimestamp,
)

/** `GET /api/v1/auth/me` */
@Serializable
data class NetworkUser(
    val id: String,
    val email: String,
    /** `null` only for accounts created before nicknames existed. */
    val nickname: String? = null,
    val createdAt: RinneTimestamp,
    /** The account is to be deleted: offer to take it back (`POST /api/v1/auth/account/restore`). */
    val deletion: NetworkAccountDeletion? = null,
)

/** `POST /api/v1/auth/password`: the other sessions end, this one goes on. */
@Serializable
data class NetworkChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String,
)

/** `GET /api/v1/auth/sessions`: a device that is signed in. `DELETE /api/v1/auth/sessions/{id}` signs it out. */
@Serializable
data class NetworkSession(
    val id: String,
    val deviceName: String? = null,
    val signedInAt: RinneTimestamp,
    /** When it last renewed its access token: up to a quarter of an hour behind. */
    val lastUsedAt: RinneTimestamp,
    /** The one that asks. */
    val isCurrent: Boolean = false,
) {
    companion object {
        const val MaxDeviceName = 100
    }
}

/** `DELETE /api/v1/auth/account`. [published] is one of [NetworkAccountDeletion.Published]. */
@Serializable
data class NetworkDeleteAccountRequest(
    val password: String,
    val published: String,
)

/** Until [deletesAt] the account can be taken back; then it goes for good. */
@Serializable
data class NetworkAccountDeletion(
    val requestedAt: RinneTimestamp,
    val deletesAt: RinneTimestamp,
    val published: String,
) {
    /** What becomes of what the person published in Agora. */
    object Published {
        /** Their articles, collections and what they wrote in discussions go. */
        const val Delete = "delete"

        /** It stays, without a name. */
        const val Keep = "keep"

        val All: List<String> = listOf(Delete, Keep)
    }
}

/** Codes of the errors of the account's endpoints. */
object AuthErrorCodes {
    /** `403`: not the password of the account. A `401` would mean that the access token is no good. */
    const val WrongPassword = "auth.wrong_password"

    /** `404` */
    const val SessionNotFound = "auth.session_not_found"

    /** `429` with `Retry-After`: too many wrong passwords. */
    const val TooManyAttempts = "auth.too_many_attempts"
}
