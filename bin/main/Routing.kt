// src/main/kotlin/com/Routing.kt (mise à jour complète)
package com

import com.models.*
import com.services.UserService
import com.services.VideoService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*

fun Application.configureRouting() {
    val userService = UserService()
    val videoService = VideoService()
    
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(
                text = "500: ${cause.message}", 
                status = HttpStatusCode.InternalServerError
            )
        }
    }
    
    routing {
        get("/") {
            call.respondText("Remakeit API v1.0 🚀")
        }
        
        get("/health") {
            call.respond(mapOf("status" to "healthy"))
        }
        
        // ========== USERS ROUTES ==========
        route("/api/v1/users") {
            
            // CREATE - POST /api/v1/users
            post {
                val request = call.receive<CreateUserRequest>()
                try {
                    val user = userService.create(request)
                    call.respond(HttpStatusCode.Created, user)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
                }
            }
            
            // READ ALL - GET /api/v1/users
            get {
                val users = userService.findAll()
                call.respond(users)
            }
            
            // READ ONE - GET /api/v1/users/{id}
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                val user = userService.findById(id)
                if (user != null) {
                    call.respond(user)
                } else {
                    call.respond(HttpStatusCode.NotFound, "User not found")
                }
            }
            
            // READ USER WITH VIDEOS - GET /api/v1/users/{id}/videos
            get("/{id}/videos") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                val userWithVideos = userService.findByIdWithVideos(id)
                if (userWithVideos != null) {
                    call.respond(userWithVideos)
                } else {
                    call.respond(HttpStatusCode.NotFound, "User not found")
                }
            }
            
            // UPDATE - PUT /api/v1/users/{id}
            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                val request = call.receive<UpdateUserRequest>()
                val user = userService.update(id, request)
                
                if (user != null) {
                    call.respond(user)
                } else {
                    call.respond(HttpStatusCode.NotFound, "User not found")
                }
            }
            
            // DELETE - DELETE /api/v1/users/{id}
            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                val deleted = userService.delete(id)
                if (deleted) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, "User not found")
                }
            }
        }
        
        // ========== VIDEOS ROUTES ==========
        route("/api/v1/videos") {
            
            // CREATE - POST /api/v1/videos
            post {
                val request = call.receive<CreateVideoRequest>()
                try {
                    val video = videoService.create(request)
                    call.respond(HttpStatusCode.Created, video)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
                }
            }
            
            // READ ALL - GET /api/v1/videos
            get {
                val userId = call.request.queryParameters["userId"]?.toIntOrNull()
                
                val videos = if (userId != null) {
                    videoService.findByUserId(userId)
                } else {
                    videoService.findAll()
                }
                
                call.respond(videos)
            }
            
            // READ ONE - GET /api/v1/videos/{id}
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                val video = videoService.findById(id)
                if (video != null) {
                    call.respond(video)
                } else {
                    call.respond(HttpStatusCode.NotFound, "Video not found")
                }
            }
            
            // UPDATE - PUT /api/v1/videos/{id}
            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                val request = call.receive<UpdateVideoRequest>()
                val video = videoService.update(id, request)
                
                if (video != null) {
                    call.respond(video)
                } else {
                    call.respond(HttpStatusCode.NotFound, "Video not found")
                }
            }
            
            // DELETE - DELETE /api/v1/videos/{id}
            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                val deleted = videoService.delete(id)
                if (deleted) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, "Video not found")
                }
            }
        }
    }
}