// src/main/kotlin/com/models/User.kt
package com.models

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

// Table SQL Users
object Users : IntIdTable("users") {
    val email = varchar("email", 255).uniqueIndex()
    val name = varchar("name", 255)
    val tier = varchar("tier", 50).default("CREATEUR") 
    val credits = integer("credits").default(300)
    val createdAt = datetime("created_at").default(LocalDateTime.now())
    val updatedAt = datetime("updated_at").default(LocalDateTime.now())
}

// DTO pour API
@Serializable
data class User(
    val id: Int,
    val email: String,
    val name: String,
    val tier: String,
    val credits: Int,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class CreateUserRequest(
    val email: String,
    val name: String,
    val tier: String = "CREATEUR"
)

@Serializable
data class UpdateUserRequest(
    val name: String? = null,
    val tier: String? = null,
    val credits: Int? = null
)

@Serializable
data class UserWithVideos(
    val id: Int,
    val email: String,
    val name: String,
    val tier: String,
    val credits: Int,
    val videos: List<Video>,
    val createdAt: String
)