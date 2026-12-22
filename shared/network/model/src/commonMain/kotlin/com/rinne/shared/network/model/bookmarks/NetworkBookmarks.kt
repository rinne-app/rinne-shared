package com.rinne.shared.network.model.bookmarks

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.sync.SyncField
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer

/**
 * A folder of bookmarks, as synced. Writable fields: `name`, `parentId` (the folder it is in; `null` = top
 * level), `position` (its place in the user's order: a key compared as text). The same folders show in every
 * scope. Deleting a folder moves its bookmarks to Unsorted; the apps do it, the server keeps no references.
 */
@Serializable
data class NetworkBookmarkFolder(
    val id: String,
    val name: String,
    val createdAt: RinneTimestamp,
    val updatedAt: RinneTimestamp,
    val parentId: String? = null,
    val position: String? = null,
) {
    companion object {
        const val SyncType = "bookmark_folder"
    }

    /** The writable fields: the keys of push `fields`. */
    object Fields {
        val Name = SyncField("name", String.serializer())
        val ParentId = SyncField("parentId", String.serializer().nullable)
        val Position = SyncField("position", String.serializer().nullable)

        val All: List<SyncField<*>> = listOf(Name, ParentId, Position)
    }
}

/**
 * A bookmark, as synced: the entity [entityId] of the kind [kind] (an entity reference's kind: `note`,
 * `task`, `event`, `book` …), or a passage of it. Writable fields: `kind`, `entityId`, `title` (the entity's
 * when saved; it stays when the entity is deleted), `folderId` (`null` = Unsorted), `note` (the user's own
 * words), `quote` (the passage; `null` = the whole entity), `before` and `after` (the words around the
 * passage, to find it again after edits), `heading` (the heading above it, where the bookmark leads when the
 * passage is gone), `position` (its place in the user's order of its folder: a key compared as text). Its
 * tags are tag items of the kind [SyncType]. Bookmarks inside a book are the book's own (`book_annotation`).
 */
@Serializable
data class NetworkBookmark(
    val id: String,
    val kind: String,
    val entityId: String,
    val title: String,
    val createdAt: RinneTimestamp,
    val updatedAt: RinneTimestamp,
    val folderId: String? = null,
    val note: String = "",
    val quote: String? = null,
    val before: String = "",
    val after: String = "",
    val heading: String = "",
    val position: String? = null,
) {
    companion object {
        const val SyncType = "bookmark"
    }

    /** The writable fields: the keys of push `fields`. */
    object Fields {
        val Kind = SyncField("kind", String.serializer())
        val EntityId = SyncField("entityId", String.serializer())
        val Title = SyncField("title", String.serializer())
        val FolderId = SyncField("folderId", String.serializer().nullable)
        val Note = SyncField("note", String.serializer())
        val Quote = SyncField("quote", String.serializer().nullable)
        val Before = SyncField("before", String.serializer())
        val After = SyncField("after", String.serializer())
        val Heading = SyncField("heading", String.serializer())
        val Position = SyncField("position", String.serializer().nullable)

        val All: List<SyncField<*>> = listOf(Kind, EntityId, Title, FolderId, Note, Quote, Before, After, Heading, Position)
    }
}
