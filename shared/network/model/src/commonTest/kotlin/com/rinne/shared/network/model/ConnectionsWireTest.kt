package com.rinne.shared.network.model

import com.rinne.libraries.date.time.core.toIsoString
import com.rinne.shared.network.model.connections.AccessLevel
import com.rinne.shared.network.model.connections.AccessType
import com.rinne.shared.network.model.connections.ActivityAction
import com.rinne.shared.network.model.connections.ConnectionAccess
import com.rinne.shared.network.model.connections.ConnectionKind
import com.rinne.shared.network.model.connections.NetworkConnection
import com.rinne.shared.network.model.connections.NetworkConnectionActivityPage
import com.rinne.shared.network.model.connections.NetworkConnectionUsage
import com.rinne.shared.network.model.connections.NetworkUndoConflict
import com.rinne.shared.network.model.connections.NetworkUndoConflictChange
import com.rinne.shared.network.model.connections.NetworkUsageSum
import com.rinne.shared.network.model.connections.TypeAccess
import com.rinne.shared.network.model.error.NetworkApiError
import com.rinne.shared.network.model.notes.NetworkNote
import com.rinne.shared.network.model.tasks.NetworkTaskFilter
import com.rinne.shared.network.model.tasks.NetworkTaskFolder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ConnectionsWireTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `the access types have the wire names of the design`() {
        assertEquals(
            listOf(
                "notes", "note_folders", "tasks", "task_folders", "task_statuses", "task_filters", "scopes", "tags",
                "calendars", "calendar_events", "calendar_templates", "attachments", "note_comments",
                "memorizer_folders", "memorizer_sets", "memorizer_cards", "memorizer_reviews",
            ),
            AccessType.entries.map { it.wireName },
        )
        assertEquals(AccessType.TaskFolders, AccessType.fromWireName("task_folders"))
        assertNull(AccessType.fromWireName("books"))
    }

    @Test
    fun `no sync type belongs to two access types`() {
        val syncTypes = AccessType.entries.flatMap { it.syncTypes }

        assertEquals(syncTypes.size, syncTypes.toSet().size)
        assertEquals(AccessType.Tags, AccessType.ofSyncType("tag_item"))
        assertEquals(AccessType.Notes, AccessType.ofSyncType(NetworkNote.SyncType))
        assertEquals(AccessType.TaskFilters, AccessType.ofSyncType(NetworkTaskFilter.SyncType))
        assertNull(AccessType.ofSyncType("book"))
        assertEquals(AccessType.NoteComments, AccessType.ofSyncType("note_comment"))
        assertEquals(AccessType.MemorizerCards, AccessType.ofSyncType("memorizer_card"))
        // Account settings, not content: no access type.
        assertNull(AccessType.ofSyncType("memorizer_account_settings"))
    }

    @Test
    fun `memorizer reviews are read only and the memorizer types are narrowed by folder`() {
        assertEquals(AccessLevel.Read, AccessType.MemorizerReviews.maxLevel)
        assertEquals(AccessLevel.Delete, AccessType.MemorizerCards.maxLevel)
        assertEquals(AccessLevel.Delete, AccessType.NoteComments.maxLevel)
        assertEquals("note_folder", AccessType.NoteComments.containerType)
        listOf(AccessType.MemorizerFolders, AccessType.MemorizerSets, AccessType.MemorizerCards, AccessType.MemorizerReviews).forEach {
            assertEquals("memorizer_folder", it.containerType)
        }
    }

    @Test
    fun `attachments are read only and the folder types have containers`() {
        assertEquals(AccessLevel.Read, AccessType.Attachments.maxLevel)
        assertEquals(NetworkTaskFolder.SyncType, AccessType.Tasks.containerType)
        assertFalse(AccessType.Scopes.hasContainers)
        assertTrue(AccessType.CalendarEvents.hasContainers)
        assertFalse(AccessType.TaskFilters.hasContainers)
        assertEquals(AccessLevel.Delete, AccessType.TaskFilters.maxLevel)
    }

    @Test
    fun `each level includes the ones before it`() {
        assertTrue(AccessLevel.Delete.includes(AccessLevel.Write))
        assertTrue(AccessLevel.Write.includes(AccessLevel.Read))
        assertTrue(AccessLevel.Read.includes(AccessLevel.None))
        assertFalse(AccessLevel.Read.includes(AccessLevel.Write))
    }

    @Test
    fun `the consent default reads every type in all containers`() {
        val access = ConnectionAccess.ConsentDefault

        AccessType.entries.forEach { type ->
            assertEquals(TypeAccess(AccessLevel.Read, containers = null), access[type])
        }
        assertFalse(access.allows(AccessType.Notes, AccessLevel.Write))
    }

    @Test
    fun `access is an object keyed by type and a missing type has none`() {
        val access = ConnectionAccess.NoAccess
            .with(AccessType.Notes, TypeAccess(AccessLevel.Write, containers = listOf("folder")))
            .with(AccessType.Scopes, TypeAccess(AccessLevel.Read))

        val encoded = json.parseToJsonElement(json.encodeToString(ConnectionAccess.serializer(), access)).jsonObject

        assertEquals(setOf("notes", "scopes"), encoded.keys)
        assertEquals("write", encoded.getValue("notes").jsonObject.getValue("level").jsonPrimitive.content)
        assertEquals(JsonArray(listOf(JsonPrimitive("folder"))), encoded.getValue("notes").jsonObject["containers"])
        assertEquals(TypeAccess.None, access[AccessType.Tasks])
        assertEquals(access, json.decodeFromString(ConnectionAccess.serializer(), encoded.toString()))
    }

    @Test
    fun `access from a newer server keeps the known types and drops the others`() {
        val wire = """{"notes":{"level":"delete","containers":null},"books":{"level":"read"}}"""

        val access = json.decodeFromString(ConnectionAccess.serializer(), wire)

        assertEquals(mapOf(AccessType.Notes to TypeAccess(AccessLevel.Delete)), access.types)
    }

    @Test
    fun `a connection survives wire decoding`() {
        val wire = """{"id":"c1","name":"Claude Code","kind":"pat","createdAt":"2026-11-12T10:00:00Z",""" +
            """"lastUsedAt":null,"access":{"tasks":{"level":"read","containers":["f1"]}}}"""

        val connection = json.decodeFromString(NetworkConnection.serializer(), wire)

        assertEquals(ConnectionKind.Pat, connection.kind)
        assertNull(connection.lastUsedAt)
        assertEquals(listOf("f1"), connection.access[AccessType.Tasks].containers)
        assertEquals(connection, json.decodeFromString(NetworkConnection.serializer(), json.encodeToString(NetworkConnection.serializer(), connection)))
    }

    @Test
    fun `an activity page carries the changed fields and the next cursor`() {
        val wire = """{"entries":[{"id":"a1","connectionId":"c1","at":"2026-11-12T10:00:00Z","tool":"note_update",""" +
            """"entityType":"note","entityId":"n1","action":"update","before":{"title":"Old"},"after":{"title":"New"},""" +
            """"resultVersion":42,"undoneAt":null}],"cursor":"next"}"""

        val page = json.decodeFromString(NetworkConnectionActivityPage.serializer(), wire)
        val entry = page.entries.single()

        assertEquals(ActivityAction.Update, entry.action)
        assertEquals("Old", entry.before?.getValue("title")?.jsonPrimitive?.content)
        assertEquals(42, entry.resultVersion)
        assertEquals("next", page.cursor)
    }

    @Test
    fun `an undo conflict reads as an api error too`() {
        val conflict = NetworkUndoConflict(
            code = NetworkUndoConflict.Code,
            message = "changed since",
            entityType = "note",
            entityId = "n1",
            changes = listOf(
                NetworkUndoConflictChange(
                    field = "title",
                    undoValue = JsonPrimitive("Old"),
                    changeValue = JsonPrimitive("New"),
                    currentValue = JsonPrimitive("Newer"),
                ),
            ),
        )
        val wire = json.encodeToString(NetworkUndoConflict.serializer(), conflict)

        assertEquals(NetworkUndoConflict.Code, json.decodeFromString(NetworkApiError.serializer(), wire).code)
        assertEquals(conflict, json.decodeFromString(NetworkUndoConflict.serializer(), wire))
    }

    @Test
    fun `usage names its days as dates and an older server's connection has none`() {
        val usage = json.decodeFromString<NetworkConnectionUsage>(
            """{"connectionId":"c","from":"2026-12-01","to":"2026-12-29","total":{"calls":2,"tokensRead":30,"tokensWritten":4},""" +
                """"days":[{"day":"2026-12-29","total":{"calls":2,"tokensRead":30,"tokensWritten":4},"tools":[]}]}""",
        )
        assertEquals("2026-12-29", usage.days.single().day.toIsoString())
        assertEquals(NetworkUsageSum(2, 30, 4), usage.total)
        assertTrue(usage.estimated)

        val old = """{"id":"c","name":"Claude","kind":"pat","createdAt":"2026-12-29T00:00:00Z","access":{}}"""
        assertNull(json.decodeFromString<NetworkConnection>(old).usage)
    }
}
