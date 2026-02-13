// src/main/kotlin/com/services/UserService.kt
package com.services

import com.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq  // ← Ajouter
import org.jetbrains.exposed.sql.SqlExpressionBuilder.minus 
import java.time.LocalDateTime

class UserService {
    
    // CREATE
    fun create(request: CreateUserRequest): User = transaction {
        // Vérifier si email existe déjà
        val existing = Users.select { Users.email eq request.email }.singleOrNull()
        if (existing != null) {
            throw Exception("Email already exists")
        }
        
        val id = Users.insertAndGetId {
            it[email] = request.email
            it[name] = request.name
            it[tier] = request.tier
            it[credits] = when(request.tier) {
                "CREATEUR" -> 300
                "EXPERT" -> 600
                "PROFESSIONNEL" -> Int.MAX_VALUE
                else -> 300
            }
            it[createdAt] = LocalDateTime.now()
            it[updatedAt] = LocalDateTime.now()
        }
        
        findById(id.value)!!
    }
    
    // READ - tous
    fun findAll(): List<User> = transaction {
        Users.selectAll().map { toUser(it) }
    }
    
    // READ - par ID
    fun findById(id: Int): User? = transaction {
        Users.select { Users.id eq id }
            .map { toUser(it) }
            .singleOrNull()
    }
    
    // READ - par email
    fun findByEmail(email: String): User? = transaction {
        Users.select { Users.email eq email }
            .map { toUser(it) }
            .singleOrNull()
    }
    
    // READ - User avec ses vidéos
    fun findByIdWithVideos(id: Int): UserWithVideos? = transaction {
        val user = findById(id) ?: return@transaction null
        
        val videos = Videos
            .select { Videos.userId eq id }
            .map { VideoService().toVideo(it) }
        
        UserWithVideos(
            id = user.id,
            email = user.email,
            name = user.name,
            tier = user.tier,
            credits = user.credits,
            videos = videos,
            createdAt = user.createdAt
        )
    }
    
    // UPDATE
    fun update(id: Int, request: UpdateUserRequest): User? = transaction {
        val updated = Users.update({ Users.id eq id }) {
            request.name?.let { name -> it[Users.name] = name }
            request.tier?.let { tier -> it[Users.tier] = tier }
            request.credits?.let { credits -> it[Users.credits] = credits }
            it[updatedAt] = LocalDateTime.now()
        }
        
        if (updated > 0) findById(id) else null
    }
    
    // DELETE
    fun delete(id: Int): Boolean = transaction {
        // Supprimer d'abord les vidéos de l'utilisateur
        Videos.deleteWhere { Videos.userId eq id }
        
        // Puis supprimer l'utilisateur
        Users.deleteWhere { Users.id eq id } > 0
    }
    
    // Déduire des crédits
    fun deductCredits(userId: Int, amount: Int): Boolean = transaction {
        val user = findById(userId) ?: return@transaction false
        
        if (user.credits < amount && user.tier != "PROFESSIONNEL") {
            throw Exception("Insufficient credits")
        }
        
        Users.update({ Users.id eq userId }) {
            it[credits] = credits - amount
            it[updatedAt] = LocalDateTime.now()
        }
        
        true
    }
    
    // Mapper Row -> User DTO
    private fun toUser(row: ResultRow): User = User(
        id = row[Users.id].value,
        email = row[Users.email],
        name = row[Users.name],
        tier = row[Users.tier],
        credits = row[Users.credits],
        createdAt = row[Users.createdAt].toString(),
        updatedAt = row[Users.updatedAt].toString()
    )
}