package com.rinne.shared.network.model.preferences

/**
 * What a person chose for the apps on all their devices (theme, forms of dates, …), as synced: one entity per
 * space, whose id is the space's id (space ids are UUIDv7, as sync ids must be).
 *
 * It is an open map: beside `id`, `createdAt` and `updatedAt` the entity has one property per preference, `"app.look": "…"`,
 * and each is a writable field of its own with a version of its own. So a preference that a client or the server doesn't
 * know stays as it is, and two devices that changed different ones keep both. A value is a text the clients agree on; `null`
 * takes the preference away, and it isn't in the entity any more.
 */
object NetworkAccountPreferences {
    const val SyncType: String = "account_preferences"

    const val MaxKeyLength: Int = 64
    const val MaxValueLength: Int = 8_000
    const val MaxPreferences: Int = 300

    /** Names have a dot in them (`app.look`), so none is ever a property of the entity itself. */
    fun isKey(name: String): Boolean = name.length <= MaxKeyLength && Key.matches(name)

    private val Key = Regex("[a-z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+")
}
