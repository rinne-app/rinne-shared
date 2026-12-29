package com.rinne.shared.network.model

import com.rinne.shared.network.model.preferences.NetworkAccountPreferences
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccountPreferencesTest {
    @Test
    fun `a preference is never a property of the entity itself`() {
        listOf("app.look", "app.note_size", "tasks.defaultFolder", "books.turn.arrows").forEach { assertTrue(NetworkAccountPreferences.isKey(it), it) }
        listOf("id", "createdAt", "updatedAt", "", ".look", "app.", "app..look", "app.lo ok", "app." + "x".repeat(64)).forEach { assertFalse(NetworkAccountPreferences.isKey(it), it) }
    }
}
