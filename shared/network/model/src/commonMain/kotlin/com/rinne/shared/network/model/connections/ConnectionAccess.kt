package com.rinne.shared.network.model.connections

import com.rinne.shared.network.model.attachments.NetworkAttachment
import com.rinne.shared.network.model.calendar.NetworkCalendar
import com.rinne.shared.network.model.calendar.NetworkCalendarEvent
import com.rinne.shared.network.model.calendar.NetworkCalendarTemplate
import com.rinne.shared.network.model.calendar.NetworkCalendarTemplateEvent
import com.rinne.shared.network.model.comments.NetworkNoteComment
import com.rinne.shared.network.model.comments.NetworkNoteCommentThread
import com.rinne.shared.network.model.memorizer.NetworkMemorizerCard
import com.rinne.shared.network.model.memorizer.NetworkMemorizerFolder
import com.rinne.shared.network.model.memorizer.NetworkMemorizerReview
import com.rinne.shared.network.model.memorizer.NetworkMemorizerSet
import com.rinne.shared.network.model.notes.NetworkNote
import com.rinne.shared.network.model.notes.NetworkNoteFolder
import com.rinne.shared.network.model.scopes.NetworkScope
import com.rinne.shared.network.model.tags.NetworkTag
import com.rinne.shared.network.model.tags.NetworkTagItem
import com.rinne.shared.network.model.tasks.NetworkTask
import com.rinne.shared.network.model.tasks.NetworkTaskFilter
import com.rinne.shared.network.model.tasks.NetworkTaskFolder
import com.rinne.shared.network.model.tasks.NetworkTaskStatus
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

// What a connection (a personal access token or an OAuth client) may do with the user's content.
// Design: rinne-kmp-redesigned/docs/design/mcp.md, §3 and §4.

/**
 * The content an AI client can be given access to, one per row of the design's §3 table.
 *
 * @property syncTypes the sync types (`SyncType` of their DTOs) this access covers.
 * @property containerType the sync type of the container access can be narrowed to (`null`: the
 * type has no containers, so its access always covers all of it). Containers include their
 * descendants.
 * @property maxLevel the highest level the type can be given.
 */
@Serializable
enum class AccessType(
    val syncTypes: List<String>,
    val containerType: String? = null,
    val maxLevel: AccessLevel = AccessLevel.Delete,
) {
    @SerialName("notes") Notes(listOf(NetworkNote.SyncType), NetworkNoteFolder.SyncType),
    @SerialName("note_folders") NoteFolders(listOf(NetworkNoteFolder.SyncType), NetworkNoteFolder.SyncType),
    @SerialName("tasks") Tasks(listOf(NetworkTask.SyncType), NetworkTaskFolder.SyncType),
    @SerialName("task_folders") TaskFolders(listOf(NetworkTaskFolder.SyncType), NetworkTaskFolder.SyncType),
    @SerialName("task_statuses") TaskStatuses(listOf(NetworkTaskStatus.SyncType)),

    /** Saved task filters (filter presets). */
    @SerialName("task_filters") TaskFilters(listOf(NetworkTaskFilter.SyncType)),
    @SerialName("scopes") Scopes(listOf(NetworkScope.SyncType)),

    /** Tagging an item also needs [AccessLevel.Write] on the item's type. */
    @SerialName("tags") Tags(listOf(NetworkTag.SyncType, NetworkTagItem.SyncType)),
    @SerialName("calendars") Calendars(listOf(NetworkCalendar.SyncType)),
    @SerialName("calendar_events") CalendarEvents(listOf(NetworkCalendarEvent.SyncType), NetworkCalendar.SyncType),
    @SerialName("calendar_templates") CalendarTemplates(
        listOf(NetworkCalendarTemplate.SyncType, NetworkCalendarTemplateEvent.SyncType),
    ),

    /** Metadata and a download link; the container is the owning note's folder. */
    @SerialName("attachments") Attachments(listOf(NetworkAttachment.SyncType), NetworkNoteFolder.SyncType, AccessLevel.Read),

    /** Comment threads on notes and their comments; the container is the commented note's folder. */
    @SerialName("note_comments") NoteComments(
        listOf(NetworkNoteCommentThread.SyncType, NetworkNoteComment.SyncType),
        NetworkNoteFolder.SyncType,
    ),

    /** Memorizer folders are flat: a selected folder is visible itself (there is nothing below it but sets). */
    @SerialName("memorizer_folders") MemorizerFolders(listOf(NetworkMemorizerFolder.SyncType), NetworkMemorizerFolder.SyncType),

    /** Sets of cards; the container is the set's folder (a set in no folder is at the top level, "Unsorted"). */
    @SerialName("memorizer_sets") MemorizerSets(listOf(NetworkMemorizerSet.SyncType), NetworkMemorizerFolder.SyncType),

    /** Cards; the container is their set's folder. */
    @SerialName("memorizer_cards") MemorizerCards(listOf(NetworkMemorizerCard.SyncType), NetworkMemorizerFolder.SyncType),

    /**
     * The review log (what practice recorded), **read only**: written entries would change the cards'
     * schedules. The container is the card's set's folder.
     */
    @SerialName("memorizer_reviews") MemorizerReviews(
        listOf(NetworkMemorizerReview.SyncType),
        NetworkMemorizerFolder.SyncType,
        AccessLevel.Read,
    ),
    ;

    val hasContainers: Boolean get() = containerType != null

    /** The name on the wire and in the stored access (`notes`, `task_folders`, …). */
    val wireName: String get() = serializer().descriptor.getElementName(ordinal)

    companion object {
        /** The type with [wireName], `null` for a name this version doesn't know. */
        fun fromWireName(wireName: String): AccessType? = entries.firstOrNull { it.wireName == wireName }

        /** The access type that covers [syncType], `null` if none does. */
        fun ofSyncType(syncType: String): AccessType? = entries.firstOrNull { syncType in it.syncTypes }
    }
}

/** How much a connection may do with one [AccessType], each level including the ones before it. */
@Serializable
enum class AccessLevel {
    @SerialName("none") None,
    @SerialName("read") Read,

    /** Read, create, edit and move. */
    @SerialName("write") Write,

    /** Write and delete. */
    @SerialName("delete") Delete,
    ;

    /** This level allows everything [level] does. */
    fun includes(level: AccessLevel): Boolean = this >= level
}

/**
 * A connection's access to one [AccessType].
 *
 * @property containers the ids of the containers (of [AccessType.containerType]) it is limited to,
 * their descendants included; `null` means all of them. Always `null` for a type without containers.
 */
@Serializable
data class TypeAccess(
    val level: AccessLevel,
    val containers: List<String>? = null,
) {
    companion object {
        val None = TypeAccess(AccessLevel.None)
    }
}

/**
 * A connection's access to every [AccessType]. On the wire and in storage a JSON object keyed by
 * [AccessType.wireName]: `{ "notes": { "level": "read", "containers": null }, … }`. A type that is
 * missing has no access ([TypeAccess.None]), so a type added later starts at `none` for every existing
 * connection; a key this version doesn't know is dropped when reading.
 */
@Serializable(with = ConnectionAccessSerializer::class)
data class ConnectionAccess(val types: Map<AccessType, TypeAccess>) {

    operator fun get(type: AccessType): TypeAccess = types[type] ?: TypeAccess.None

    /** [type]'s level includes [level] (containers aside). */
    fun allows(type: AccessType, level: AccessLevel): Boolean = get(type).level.includes(level)

    /** This access with [type]'s replaced by [access]. */
    fun with(type: AccessType, access: TypeAccess): ConnectionAccess = ConnectionAccess(types + (type to access))

    companion object {
        /** No access to anything. */
        val NoAccess = ConnectionAccess(emptyMap())

        /** What the consent page and the New token sheet start from: every type `read`, all containers. */
        val ConsentDefault = ConnectionAccess(AccessType.entries.associateWith { TypeAccess(AccessLevel.Read) })
    }
}

internal object ConnectionAccessSerializer : KSerializer<ConnectionAccess> {
    private val delegate = MapSerializer(String.serializer(), TypeAccess.serializer())

    @OptIn(ExperimentalSerializationApi::class)
    override val descriptor: SerialDescriptor = SerialDescriptor("ConnectionAccess", delegate.descriptor)

    override fun serialize(encoder: Encoder, value: ConnectionAccess) {
        val byName = AccessType.entries.mapNotNull { type -> value.types[type]?.let { type.wireName to it } }.toMap()
        encoder.encodeSerializableValue(delegate, byName)
    }

    override fun deserialize(decoder: Decoder): ConnectionAccess {
        val byName = decoder.decodeSerializableValue(delegate)
        return ConnectionAccess(
            byName.mapNotNull { (name, access) -> AccessType.fromWireName(name)?.let { it to access } }.toMap(),
        )
    }
}
