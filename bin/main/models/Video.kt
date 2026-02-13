// src/main/kotlin/com/models/Video.kt (mise à jour)
package com.models

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

// Table SQL avec Foreign Key vers Users
object Videos : IntIdTable("videos") {
    val userId = reference("user_id", Users) // ← Foreign Key
    val title = varchar("title", 255)
    val ytUrl = varchar("yt_url", 500)
    val status = varchar("status", 50).default("pending")
    val outputUrl = varchar("output_url", 500).nullable()
    val durationSeconds = integer("duration_seconds").default(60)
    val createdAt = datetime("created_at").default(LocalDateTime.now())
    val updatedAt = datetime("updated_at").default(LocalDateTime.now())
}

// DTO pour API
@Serializable
data class Video(
    val id: Int,
    val userId: Int, // ← Ajouté
    val title: String,
    val ytUrl: String,
    val status: String,
    val outputUrl: String? = null,
    val durationSeconds: Int,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class CreateVideoRequest(
    val userId: Int, // ← Ajouté
    val title: String,
    val ytUrl: String,
    val durationSeconds: Int = 60
)

@Serializable
data class UpdateVideoRequest(
    val title: String? = null,
    val status: String? = null,
    val outputUrl: String? = null,
    val durationSeconds: Int? = null
)