package com.rinne.shared.network.model

import com.rinne.shared.network.model.attachments.NetworkAttachment
import com.rinne.shared.network.model.bookmarks.NetworkBookmark
import com.rinne.shared.network.model.bookmarks.NetworkBookmarkFolder
import com.rinne.shared.network.model.books.NetworkBook
import com.rinne.shared.network.model.books.NetworkBookAnnotation
import com.rinne.shared.network.model.books.NetworkBookFolder
import com.rinne.shared.network.model.books.NetworkBookHighlightStatus
import com.rinne.shared.network.model.calendar.NetworkCalendar
import com.rinne.shared.network.model.calendar.NetworkCalendarEvent
import com.rinne.shared.network.model.calendar.NetworkCalendarTemplate
import com.rinne.shared.network.model.calendar.NetworkCalendarTemplateEvent
import com.rinne.shared.network.model.comments.NetworkNoteComment
import com.rinne.shared.network.model.comments.NetworkNoteCommentThread
import com.rinne.shared.network.model.memorizer.NetworkMemorizerAccountSettings
import com.rinne.shared.network.model.memorizer.NetworkMemorizerCard
import com.rinne.shared.network.model.memorizer.NetworkMemorizerFolder
import com.rinne.shared.network.model.memorizer.NetworkMemorizerReview
import com.rinne.shared.network.model.memorizer.NetworkMemorizerSet
import com.rinne.shared.network.model.notes.NetworkNote
import com.rinne.shared.network.model.notes.NetworkNoteFolder
import com.rinne.shared.network.model.scopes.NetworkScope
import com.rinne.shared.network.model.scopes.NetworkScopeItem
import com.rinne.shared.network.model.scopes.NetworkScopeSchedule
import com.rinne.shared.network.model.sync.SyncField
import com.rinne.shared.network.model.sync.SyncFieldValue
import com.rinne.shared.network.model.sync.readSyncField
import com.rinne.shared.network.model.sync.syncFields
import com.rinne.shared.network.model.tags.NetworkTag
import com.rinne.shared.network.model.tags.NetworkTagItem
import com.rinne.shared.network.model.tasks.NetworkTask
import com.rinne.shared.network.model.tasks.NetworkTaskFilter
import com.rinne.shared.network.model.tasks.NetworkTaskFolder
import com.rinne.shared.network.model.tasks.NetworkTaskStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.json.JsonObject

class SyncFieldsTest {

    private fun assertFieldsOf(descriptor: SerialDescriptor, fields: List<SyncField<*>>) {
        val properties = (0 until descriptor.elementsCount).map { descriptor.getElementName(it) }.toSet()
        fields.forEach { field -> assertTrue(field.name in properties, "${field.name} is not a property of ${descriptor.serialName}") }
    }

    @Test
    fun `every sync field is a property of its DTO`() {
        assertFieldsOf(NetworkCalendar.serializer().descriptor, NetworkCalendar.Fields.All)
        assertFieldsOf(NetworkCalendarEvent.serializer().descriptor, NetworkCalendarEvent.Fields.All)
        assertFieldsOf(NetworkCalendarTemplate.serializer().descriptor, NetworkCalendarTemplate.Fields.All)
        assertFieldsOf(NetworkCalendarTemplateEvent.serializer().descriptor, NetworkCalendarTemplateEvent.Fields.All)
        assertFieldsOf(NetworkNote.serializer().descriptor, NetworkNote.Fields.All)
        assertFieldsOf(NetworkNoteFolder.serializer().descriptor, NetworkNoteFolder.Fields.All)
        assertFieldsOf(NetworkAttachment.serializer().descriptor, NetworkAttachment.Fields.All)
        assertFieldsOf(NetworkScope.serializer().descriptor, NetworkScope.Fields.All)
        assertFieldsOf(NetworkTask.serializer().descriptor, NetworkTask.Fields.All)
        assertFieldsOf(NetworkTaskFolder.serializer().descriptor, NetworkTaskFolder.Fields.All)
        assertFieldsOf(NetworkTaskStatus.serializer().descriptor, NetworkTaskStatus.Fields.All)
        assertFieldsOf(NetworkTaskFilter.serializer().descriptor, NetworkTaskFilter.Fields.All)
        assertFieldsOf(NetworkTag.serializer().descriptor, NetworkTag.Fields.All)
        assertFieldsOf(NetworkTagItem.serializer().descriptor, NetworkTagItem.Fields.All)
        assertFieldsOf(NetworkNoteCommentThread.serializer().descriptor, NetworkNoteCommentThread.Fields.All)
        assertFieldsOf(NetworkNoteComment.serializer().descriptor, NetworkNoteComment.Fields.All)
        assertFieldsOf(NetworkBook.serializer().descriptor, NetworkBook.Fields.All)
        assertFieldsOf(NetworkBookFolder.serializer().descriptor, NetworkBookFolder.Fields.All)
        assertFieldsOf(NetworkBookAnnotation.serializer().descriptor, NetworkBookAnnotation.Fields.All)
        assertFieldsOf(NetworkBookHighlightStatus.serializer().descriptor, NetworkBookHighlightStatus.Fields.All)
        assertFieldsOf(NetworkMemorizerFolder.serializer().descriptor, NetworkMemorizerFolder.Fields.All)
        assertFieldsOf(NetworkMemorizerSet.serializer().descriptor, NetworkMemorizerSet.Fields.All)
        assertFieldsOf(NetworkMemorizerAccountSettings.serializer().descriptor, NetworkMemorizerAccountSettings.Fields.All)
        assertFieldsOf(NetworkMemorizerCard.serializer().descriptor, NetworkMemorizerCard.Fields.All)
        assertFieldsOf(NetworkMemorizerReview.serializer().descriptor, NetworkMemorizerReview.Fields.All)
        assertFieldsOf(NetworkBookmarkFolder.serializer().descriptor, NetworkBookmarkFolder.Fields.All)
        assertFieldsOf(NetworkBookmark.serializer().descriptor, NetworkBookmark.Fields.All)
    }

    @Test
    fun `nested values round-trip as fields`() {
        val items = listOf(NetworkScopeItem(NetworkScopeItem.AppNotes, "folder-1"))
        val schedule = NetworkScopeSchedule(enabled = true, days = listOf(1, 2, 3, 4, 5), startMinute = 540, endMinute = 1080)
        val fields = syncFields {
            set(NetworkScope.Fields.Items, items)
            set(NetworkScope.Fields.Schedule, schedule)
        }
        assertEquals(SyncFieldValue.Present(items), fields.readSyncField(NetworkScope.Fields.Items))
        assertEquals(SyncFieldValue.Present(schedule), fields.readSyncField(NetworkScope.Fields.Schedule))
    }

    @Test
    fun `fields round-trip through the builder and the reader`() {
        val fields = syncFields {
            set(NetworkNote.Fields.Title, "Plan")
            set(NetworkNote.Fields.FolderId, null)
        }
        assertEquals(SyncFieldValue.Present("Plan"), fields.readSyncField(NetworkNote.Fields.Title))
        assertEquals(SyncFieldValue.Present(null), fields.readSyncField(NetworkNote.Fields.FolderId))
        assertEquals(SyncFieldValue.Absent, fields.readSyncField(NetworkNote.Fields.Content))
        val wrongType = JsonObject(mapOf("title" to JsonObject(emptyMap())))
        assertIs<SyncFieldValue.Invalid>(wrongType.readSyncField(NetworkNote.Fields.Title))
    }

    @Test
    fun `lists of a task and a folder round-trip as fields`() {
        val fields = syncFields {
            set(NetworkTask.Fields.NoteIds, listOf("note-1", "note-2"))
            set(NetworkTaskFolder.Fields.Statuses, NetworkTaskStatus.BuiltIn.Defaults)
        }
        assertEquals(SyncFieldValue.Present(listOf("note-1", "note-2")), fields.readSyncField(NetworkTask.Fields.NoteIds))
        assertEquals(SyncFieldValue.Present(NetworkTaskStatus.BuiltIn.Defaults), fields.readSyncField(NetworkTaskFolder.Fields.Statuses))
    }
}
