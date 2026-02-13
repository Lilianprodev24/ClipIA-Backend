// src/main/kotlin/com/services/VideoService.kt (mise à jour)
package com.services

import com.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq  // ← Ajouter
import org.jetbrains.exposed.sql.SqlExpressionBuilder.minus 
import java.time.LocalDateTime

class VideoService {
    
    // CREATE
    fun create(request: CreateVideoRequest): Video = transaction {
        // Vérifier que l'utilisateur existe
        val userExists = Users.select { Users.id eq request.userId }.count() > 0
        if (!userExists) {
            throw Exception("User not found")
        }
        
        val id = Videos.insertAndGetId {
            it[userId] = request.userId
            it[title] = request.title
            it[ytUrl] = request.ytUrl
            it[durationSeconds] = request.durationSeconds
            it[createdAt] = LocalDateTime.now()
            it[updatedAt] = LocalDateTime.now()
        }
        
        findById(id.value)!!
    }
    
    // READ - tous
    fun findAll(): List<Video> = transaction {
        Videos.selectAll().map { toVideo(it) }
    }
    
    // READ - par ID
    fun findById(id: Int): Video? = transaction {
        Videos.select { Videos.id eq id }
            .map { toVideo(it) }
            .singleOrNull()
    }
    
    // READ - par userId
    fun findByUserId(userId: Int): List<Video> = transaction {
        Videos.select { Videos.userId eq userId }
            .map { toVideo(it) }
    }
    
    // UPDATE
    fun update(id: Int, request: UpdateVideoRequest): Video? = transaction {
        val updated = Videos.update({ Videos.id eq id }) {
            request.title?.let { title -> it[Videos.title] = title }
            request.status?.let { status -> it[Videos.status] = status }
            request.outputUrl?.let { url -> it[outputUrl] = url }
            request.durationSeconds?.let { duration -> it[durationSeconds] = duration }
            it[updatedAt] = LocalDateTime.now()
        }
        
        if (updated > 0) findById(id) else null
    }
    
    // DELETE
    fun delete(id: Int): Boolean = transaction {
        Videos.deleteWhere { Videos.id eq id } > 0
    }
    
    // Mapper Row -> Video DTO (public pour UserService)
    fun toVideo(row: ResultRow): Video = Video(
        id = row[Videos.id].value,
        userId = row[Videos.userId].value,
        title = row[Videos.title],
        ytUrl = row[Videos.ytUrl],
        status = row[Videos.status],
        outputUrl = row[Videos.outputUrl],
        durationSeconds = row[Videos.durationSeconds],
        createdAt = row[Videos.createdAt].toString(),
        updatedAt = row[Videos.updatedAt].toString()
    )
}