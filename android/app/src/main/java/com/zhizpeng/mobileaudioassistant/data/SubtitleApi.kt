package com.zhizpeng.mobileaudioassistant.data

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.zhizpeng.mobileaudioassistant.core.model.CreateJobResponse
import com.zhizpeng.mobileaudioassistant.core.model.FingerprintLookupResponse
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleDocument
import com.zhizpeng.mobileaudioassistant.core.model.SubtitleJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Url

interface SubtitleApi {
    @GET("v1/subtitles/by-fingerprint/{fingerprint}")
    suspend fun lookupByFingerprint(@Path("fingerprint") fingerprint: String): FingerprintLookupResponse

    @Multipart
    @POST("v1/jobs")
    suspend fun createJob(
        @Part file: MultipartBody.Part,
        @Part("fingerprint") fingerprint: String,
        @Part("filename") filename: String,
        @Part("sizeBytes") sizeBytes: Long,
        @Part("durationMs") durationMs: Long,
        @Part("sourceLang") sourceLang: String,
        @Part("targetLang") targetLang: String,
    ): CreateJobResponse

    @GET("v1/jobs/{jobId}")
    suspend fun getJob(@Path("jobId") jobId: String): SubtitleJob

    @GET("v1/jobs/{jobId}/subtitle")
    suspend fun getJobSubtitle(@Path("jobId") jobId: String): SubtitleDocument

    @GET
    suspend fun getSubtitleByUrl(@Url url: String): SubtitleDocument
}

object SubtitleApiFactory {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    fun create(baseUrl: String): SubtitleApi {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(normalizeBaseUrl(baseUrl))
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SubtitleApi::class.java)
    }

    private fun normalizeBaseUrl(baseUrl: String): String {
        return if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
    }
}
