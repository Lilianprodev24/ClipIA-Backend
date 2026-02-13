package com

import io.ktor.server.application.*
import com.plugins.configureDatabase 

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureDatabase()
    configureHTTP()
    configureSerialization()
    configureRouting()
}
