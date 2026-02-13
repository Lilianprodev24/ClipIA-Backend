// src/main/kotlin/com/plugins/Database.kt
package com.plugins

import com.models.Users
import com.models.Videos
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureDatabase() {
    val config = HikariConfig().apply {
        jdbcUrl = "jdbc:postgresql://localhost:5432/remakeit"
        driverClassName = "org.postgresql.Driver"
        username = "postgres"
        password = "postgres"
        
        maximumPoolSize = 10
        minimumIdle = 2
        idleTimeout = 600000
        connectionTimeout = 30000
        maxLifetime = 1800000
        
        isAutoCommit = false
        transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        
        validate()
    }
    
    val dataSource = HikariDataSource(config)
    Database.connect(dataSource)
    
    // Créer les tables
    transaction {
        SchemaUtils.create(Users)
        SchemaUtils.create(Videos)
    }
    
    println("✅ PostgreSQL Database configured and tables created")
}