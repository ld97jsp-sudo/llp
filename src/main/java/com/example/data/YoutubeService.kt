package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class YoutubeSearchResponse(
    val items: List<YoutubeSearchItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YoutubeSearchItem(
    val id: YoutubeId,
    val snippet: YoutubeSnippet
)

@JsonClass(generateAdapter = true)
data class YoutubeId(
    val videoId: String? = null
)

@JsonClass(generateAdapter = true)
data class YoutubeVideoListResponse(
    val items: List<YoutubeVideoItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YoutubeVideoItem(
    val id: String,
    val snippet: YoutubeSnippet
)

@JsonClass(generateAdapter = true)
data class YoutubeSnippet(
    val title: String,
    val description: String,
    val thumbnails: YoutubeThumbnails,
    val channelTitle: String
)

@JsonClass(generateAdapter = true)
data class YoutubeThumbnails(
    val default: YoutubeThumbnailDetails? = null,
    val medium: YoutubeThumbnailDetails? = null,
    val high: YoutubeThumbnailDetails? = null
)

@JsonClass(generateAdapter = true)
data class YoutubeThumbnailDetails(
    val url: String
)

interface YoutubeService {
    @GET("youtube/v3/search")
    suspend fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("maxResults") maxResults: Int = 15,
        @Query("q") query: String,
        @Query("type") type: String = "video",
        @Query("key") key: String
    ): YoutubeSearchResponse

    @GET("youtube/v3/videos")
    suspend fun getPopularVideos(
        @Query("part") part: String = "snippet",
        @Query("chart") chart: String = "mostPopular",
        @Query("maxResults") maxResults: Int = 15,
        @Query("key") key: String
    ): YoutubeVideoListResponse
}

object YoutubeClientBuilder {
    fun create(): YoutubeService {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        return retrofit.create(YoutubeService::class.java)
    }
}

data class YoutubeVideoModel(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val channelTitle: String
)
