package com.libro.app.data.model

import com.squareup.moshi.Json

// Episodes are now embedded in the books response
// Keep Episode in the same model package

data class Book(
    @Json(name = "book_uuid")
    val bookUuid: String,
    val format: String,
    val title: String,
    @Json(name = "cover_img_front")
    val coverImgFront: String?,
    @Json(name = "cover_img_back")
    val coverImgBack: String?,
    @Json(name = "about_book")
    val aboutBook: String?,
    @Json(name = "about_author")
    val aboutAuthor: String?,
    val pagecount: Int?,
    val wordcount: Int?,
    val tags: String?,
    val rating: Double,
    val reads: Int,
    val reviewcount: Int,
    @Json(name = "publish_status")
    val publishStatus: String,
    @Json(name = "sponsored_status")
    val sponsoredStatus: String,
    val isBookmarked: Boolean,
    val isDownloaded: Boolean,
    val createdAt: String,
    val updatedAt: String?,
    val publishedAt: String?,
    val price: Price,
    @Json(name = "is_local")
    val isLocal: Int,
    @Json(name = "is_open_licensed")
    val isOpenLicensed: Int,
    @Json(name = "has_voicebook")
    val hasVoicebook: Boolean
    ,
    @Json(name = "episodes")
    val episodes: List<Episode>? = null
)

data class Price(
    val ngn: String,
    val usd: String
)

data class BooksResponse(
    val message: String,
    val data: List<Book>
)
