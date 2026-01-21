package com.example.apicalling.network
import retrofit2.http.GET
import retrofit2.http.Query

interface BookApiService {
    @GET("volumes")
    suspend fun getBooks(@Query("q") query: String): BookResponse
}

// These classes match the JSON levels: items -> volumeInfo -> title/authors/etc
data class BookResponse(val items: List<BookItem>?)
data class BookItem(val id: String, val volumeInfo: VolumeInfo)
data class VolumeInfo(
    val title: String,
    val authors: List<String>?,
    val description: String?,
    val imageLinks: ImageLinks?
)
data class ImageLinks(val thumbnail: String)