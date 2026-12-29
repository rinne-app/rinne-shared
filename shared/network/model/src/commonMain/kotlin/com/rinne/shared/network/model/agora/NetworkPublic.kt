package com.rinne.shared.network.model.agora

import com.rinne.libraries.date.time.core.RinneTimestamp
import com.rinne.shared.network.model.articles.NetworkArticleContent
import com.rinne.shared.network.model.encyclopedia.NetworkOrigin
import com.rinne.shared.network.model.encyclopedia.NetworkPageContent
import com.rinne.shared.network.model.encyclopedia.NetworkPlaceInHandbook
import kotlinx.serialization.Serializable

/*
 * What everybody reads without signing in, search engines too: `GET public/…`. Things of their own rather than those of the
 * app, so that nothing new of the app comes here by itself. No reader, no ids of people.
 */

/** Somebody who lets everyone see their profile; whoever doesn't is left out or `null`. */
@Serializable
data class NetworkPublicPerson(
    val name: String,
    /** A made-up person of the demo data. */
    val isDemo: Boolean = false,
)

@Serializable
data class NetworkPublicTopic(val slug: String, val name: String)

@Serializable
data class NetworkPublicVersion(
    val number: Int,
    val at: RinneTimestamp,
    /** What changed, in the words of whoever changed it. */
    val note: String = "",
    /** When somebody else read it over; `null` when nobody did. Only of pages. */
    val checkedAt: RinneTimestamp? = null,
)

/** `GET public/pages/{slug}`. An address that was merged answers with the page it is part of now: [slug] is then another. */
@Serializable
data class NetworkPublicPage(
    val slug: String,
    val kind: String,
    val content: NetworkPageContent,
    val version: NetworkPublicVersion,
    val topics: List<NetworkPublicTopic> = emptyList(),
    val image: NetworkAgoraImage? = null,
    /** Those that stand in the text. The addresses are valid for a quarter of an hour. */
    val images: List<NetworkAgoraImage> = emptyList(),
    val origin: NetworkOrigin? = null,
    val minutes: Int = 1,
    val handbooks: List<NetworkPlaceInHandbook> = emptyList(),
)

@Serializable
data class NetworkPublicAuthor(val person: NetworkPublicPerson, /** Of CRediT. */ val roles: List<String> = emptyList())

@Serializable
data class NetworkPublicNotice(
    /** `corrected`, `withdrawn` or `retracted`. */
    val kind: String,
    val at: RinneTimestamp,
    val reason: String,
    val fromVersion: Int? = null,
    val toVersion: Int? = null,
)

/** `GET public/articles/{slug}?version=`. Withdrawn, it has only the title, the authors and [notice]. */
@Serializable
data class NetworkPublicArticle(
    val slug: String,
    val state: String,
    val content: NetworkArticleContent,
    /** The cover and those that stand in the text, where there is one. The addresses are valid for a quarter of an hour. */
    val images: List<NetworkAgoraImage> = emptyList(),
    val version: NetworkPublicVersion,
    val latest: Int,
    val firstAt: RinneTimestamp,
    val authors: List<NetworkPublicAuthor> = emptyList(),
    /** Of an open community that stands behind it. */
    val communityName: String? = null,
    val topics: List<NetworkPublicTopic> = emptyList(),
    val licence: String,
    val minutes: Int = 0,
    val notice: NetworkPublicNotice? = null,
    val isAssisted: Boolean = false,
    val isDemo: Boolean = false,
)

/** `GET public/drafts/{key}`: what the link of a draft shows, as long as it lives. Search engines mustn't keep it. */
@Serializable
data class NetworkPublicDraft(
    val content: NetworkArticleContent,
    val images: List<NetworkAgoraImage> = emptyList(),
    val author: NetworkPublicPerson? = null,
    val sharedAt: RinneTimestamp,
    /** The link ends then. */
    val until: RinneTimestamp,
)

/** `GET public/sitemap?cursor=&limit=`: every page and article there is, in no meaningful order. */
@Serializable
data class NetworkPublicSitemap(
    val entries: List<NetworkPublicAddress>,
    /** The `cursor` of the next part; `null` at the end. */
    val next: String? = null,
)

@Serializable
data class NetworkPublicAddress(/** `page` or `article`. */ val kind: String, val slug: String, val updatedAt: RinneTimestamp)
