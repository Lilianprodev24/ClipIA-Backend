package com

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.defaultheaders.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.contentnegotiation.* 
import io.ktor.serialization.kotlinx.json.*     

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json()
    }
}
