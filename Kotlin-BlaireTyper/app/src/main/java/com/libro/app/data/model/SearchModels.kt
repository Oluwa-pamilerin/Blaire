package com.libro.app.data.model

import com.squareup.moshi.Json

data class SearchResponse(
    val message: String,
    val metadata: SearchMetadata,
    val data: SearchData
)

data class SearchMetadata(
    val query: String,
    val totalResults: Int,
    val resultCounts: ResultCounts
)

data class ResultCounts(
    val books: Int,
    val users: Int,
    val clubs: Int,
    val posts: Int
)

data class SearchData(
    val books: List<SearchBook>
)

data class SearchBook(
    @Json(name = "book_uuid")
    val bookUuid: String,
    @Json(name = "publisher_uuid")
    val publisherUuid: String,
    val title: String,
    val rating: Double,
    val reads: Int,
    val reviewcount: Int,
    val isBookmarked: Boolean,
    val isDownloaded: Boolean,
    @Json(name = "publisher_firstname")
    val publisherFirstname: String,
    @Json(name = "publisher_lastname")
    val publisherLastname: String,
    @Json(name = "publisher_address")
    val publisherAddress: String,
    @Json(name = "publisher_profile_pic")
    val publisherProfilePic: String,
    val format: String,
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
    @Json(name = "book_url")
    val bookUrl: String,
    @Json(name = "publish_status")
    val publishStatus: String,
    @Json(name = "sponsored_status")
    val sponsoredStatus: String,
    val createdAt: String,
    val updatedAt: String?,
    val publishedAt: String?,
    val price: Price,
    @Json(name = "is_open_licensed")
    val isOpenLicensed: Int,
    @Json(name = "is_local")
    val isLocal: Int,
    @Json(name = "has_voicebook")
    val hasVoicebook: Boolean
)
