package com.rinne.shared.network.model.lines

import kotlinx.serialization.Serializable

/**
 * What joins a phone with the Mac that answers for it. The two seal what they say to each other; the server sees who
 * calls whom and when, never what about.
 *
 * - `WS lines/listen`: the Mac's line. Its first frame is a [NetworkMacHello], then the server sends [NetworkLineNews].
 * - `WS lines/call/{macId}`: a phone calls a Mac of its own account. It is closed at once when that Mac doesn't listen.
 * - `WS lines/answer/{call}`: the Mac takes the call it was told of.
 * - `PUT lines/letters/{id}`, `GET lines/letters?mac=`, `POST lines/letters/{id}/claim`, `POST lines/letters/{id}/done`,
 *   `DELETE lines/letters/{id}`: words for a Mac that doesn't listen now.
 */
@Serializable
data class NetworkMacHello(val macId: String)

/** [call]: a phone waits for `lines/answer/{call}`. Without it there are letters to fetch. */
@Serializable
data class NetworkLineNews(val call: String? = null)

/** Leaves a letter for a Mac. Sending it again under the same id changes nothing. */
@Serializable
data class NetworkSendLetterRequest(val macId: String, val phoneId: String, val sealed: String)

@Serializable
data class NetworkLetter(val id: String, val phoneId: String, val sealed: String)

/** The oldest first. */
@Serializable
data class NetworkLetters(val letters: List<NetworkLetter>)

object LinesLimits {
    /** Letters of one phone that may wait at once. */
    const val Letters = 20

    /** Characters of [NetworkSendLetterRequest.sealed]. */
    const val SealedLength = 65_536

    const val LetterDays = 3
}

object LinesErrorCodes {
    /** The letter isn't there: fetched and done with, taken back, or older than [LinesLimits.LetterDays] (404). */
    const val LetterNotFound = "lines.letter_not_found"

    /** It can't be taken back: the Mac has it already (409). */
    const val LetterClaimed = "lines.letter_claimed"

    /** [LinesLimits.Letters] wait already (409). */
    const val TooManyLetters = "lines.too_many_letters"
}
