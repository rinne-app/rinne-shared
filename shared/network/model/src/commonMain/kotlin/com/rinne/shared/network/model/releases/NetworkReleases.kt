package com.rinne.shared.network.model.releases

import kotlinx.serialization.Serializable

/**
 * `GET /api/v1/releases/{app}`: the newest version of an app that updates itself. Public, no account
 * needed. Its APK is `GET /api/v1/releases/{app}/{versionCode}/apk`, a redirect to the file.
 */
@Serializable
data class NetworkAppRelease(
    /** Android's `versionCode`: the greater one is the newer version. */
    val versionCode: Long,
    /** The version people see ("1.2"). */
    val versionName: String,
    /** The APK's size in bytes. */
    val size: Long,
    /** The APK's SHA-256, lowercase hex. */
    val sha256: String,
)

/** The apps that have releases, as they are called in URLs. */
object ReleasedApps {
    /** The e-ink reader (`einkApp`). */
    const val RinneReader = "rinne-reader"
}

object ReleaseErrorCodes {
    /** No such app, or nothing of it was published. */
    const val NotFound = "releases.not_found"
    const val StorageUnavailable = "releases.storage_unavailable"
}
