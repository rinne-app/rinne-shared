package com.rinne.shared.network.model.encyclopedia

import kotlinx.serialization.Serializable

/** `GET encyclopedia/handbooks`. */
@Serializable
data class NetworkHandbooks(val handbooks: List<NetworkHandbookInfo>)

/** An ordered table of contents over pages of the encyclopedia: a grammar, for one. */
@Serializable
data class NetworkHandbookInfo(
    val slug: String,
    val title: String,
    val about: String = "",
    /** The code of the language it is about, `en`; `null` for another subject. Not the language it is written in. */
    val language: String? = null,
    val pages: Int = 0,
)

/** `GET encyclopedia/handbooks/{slug}`, with an `ETag`. */
@Serializable
data class NetworkHandbook(val info: NetworkHandbookInfo, val chapters: List<NetworkHandbookChapter>)

@Serializable
data class NetworkHandbookChapter(val title: String, val pages: List<NetworkHandbookPage>)

@Serializable
data class NetworkHandbookPage(
    val slug: String,
    val title: String,
    /** How far one usually is when one learns it, `B1`; empty when it says nothing here. */
    val level: String = "",
    /** What it answers, in a line of Markdown. */
    val line: String = "",
    val note: NetworkPageNote? = null,
)

/** What an agent is told of a page so that it needn't read it. People aren't shown it. */
@Serializable
data class NetworkPageNote(
    /** When the page is the right one, and by what one knows it. */
    val text: String,
    val sections: List<NetworkNoteSection> = emptyList(),
    /** The page has changed since. */
    val isOld: Boolean = false,
)

/** [title] is that of the heading on the page. */
@Serializable
data class NetworkNoteSection(val title: String, val about: String = "")

/** `POST encyclopedia/notes`: at most 100 addresses. The unknown are left out of the answer. */
@Serializable
data class NetworkPageNotesRequest(val slugs: List<String>)

/**
 * `POST encyclopedia/find`, answered as `notes` are, with the search that found a page in `asked`: pages that have any of the words, those
 * with the most first. At most 40 searches; [topic] is an address or an id, [limit] at most 100 pages in all.
 */
@Serializable
data class NetworkFindPagesRequest(val searches: List<String>, val topic: String? = null, val limit: Int = 20)

@Serializable
data class NetworkPageNotes(val pages: List<NetworkNotedPage>)

/** [asked] is the address in the request; [slug] another one when that page was merged. */
@Serializable
data class NetworkNotedPage(
    val asked: String,
    val slug: String,
    val title: String,
    val summary: String = "",
    val note: NetworkPageNote? = null,
)

@Serializable
data class NetworkPlaceInHandbook(
    val slug: String,
    val title: String,
    val chapter: String,
    val before: NetworkHandbookNeighbour? = null,
    val after: NetworkHandbookNeighbour? = null,
)

@Serializable
data class NetworkHandbookNeighbour(val slug: String, val title: String)
