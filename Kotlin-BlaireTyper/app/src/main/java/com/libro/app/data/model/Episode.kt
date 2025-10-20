package com.libro.app.data.model

import com.squareup.moshi.Json

data class Episode(
    val uuid: String,
    @Json(name = "book_uuid")
    val bookUuid: String,
    @Json(name = "audio_url")
    val audioUrl: String,
    val text: String,
    @Json(name = "playlist_number")
    val playlistNumber: Int,
    @Json(name = "pages_converted")
    val pagesConverted: String,
    @Json(name = "is_listened")
    val isListened: Boolean,
    @Json(name = "is_last")
    val isLast: String,
    val createdAt: String,
    val updatedAt: String?
)

data class EpisodesResponse(
    val message: String,
    val data: List<Episode>
)
