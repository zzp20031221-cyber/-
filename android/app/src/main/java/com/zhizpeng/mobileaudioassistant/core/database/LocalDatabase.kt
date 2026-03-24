package com.zhizpeng.mobileaudioassistant.core.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "video_asset")
data class VideoAssetEntity(
    @PrimaryKey val id: String,
    val uri: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "mime_type") val mimeType: String,
    @ColumnInfo(name = "size_bytes") val sizeBytes: Long,
    @ColumnInfo(name = "duration_ms") val durationMs: Long,
    val fingerprint: String,
    @ColumnInfo(name = "thumbnail_path") val thumbnailPath: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "last_played_at") val lastPlayedAt: String? = null,
)

@Entity(tableName = "subtitle_track")
data class SubtitleTrackEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "video_fingerprint") val videoFingerprint: String,
    val status: String,
    @ColumnInfo(name = "source_lang") val sourceLang: String,
    @ColumnInfo(name = "target_lang") val targetLang: String,
    @ColumnInfo(name = "offset_ms") val offsetMs: Long,
    @ColumnInfo(name = "cue_count") val cueCount: Int,
    @ColumnInfo(name = "storage_path") val storagePath: String,
    @ColumnInfo(name = "server_job_id") val serverJobId: String? = null,
    @ColumnInfo(name = "model_info") val modelInfo: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "updated_at") val updatedAt: String,
)

@Entity(tableName = "subtitle_job")
data class SubtitleJobEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "video_fingerprint") val videoFingerprint: String,
    @ColumnInfo(name = "server_job_id") val serverJobId: String,
    val status: String,
    val step: String,
    val progress: Int,
    @ColumnInfo(name = "error_code") val errorCode: String? = null,
    @ColumnInfo(name = "error_message") val errorMessage: String? = null,
    @ColumnInfo(name = "retry_count") val retryCount: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: String,
    @ColumnInfo(name = "updated_at") val updatedAt: String,
)

@Dao
interface VideoAssetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(asset: VideoAssetEntity)

    @Query("SELECT * FROM video_asset ORDER BY last_played_at DESC, created_at DESC")
    suspend fun listAll(): List<VideoAssetEntity>
}

@Dao
interface SubtitleTrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(track: SubtitleTrackEntity)

    @Query("SELECT * FROM subtitle_track WHERE video_fingerprint = :fingerprint LIMIT 1")
    suspend fun findByFingerprint(fingerprint: String): SubtitleTrackEntity?
}

@Dao
interface SubtitleJobDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(job: SubtitleJobEntity)

    @Query("SELECT * FROM subtitle_job ORDER BY updated_at DESC")
    suspend fun listAll(): List<SubtitleJobEntity>
}

@Database(
    entities = [VideoAssetEntity::class, SubtitleTrackEntity::class, SubtitleJobEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AudioAssistantDatabase : RoomDatabase() {
    abstract fun videoAssetDao(): VideoAssetDao
    abstract fun subtitleTrackDao(): SubtitleTrackDao
    abstract fun subtitleJobDao(): SubtitleJobDao
}
