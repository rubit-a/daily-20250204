package com.example.cleanarchitecture.domain.entity

import java.time.LocalDateTime
import java.util.*

data class User(
    val id: String,
    var name: String,
    var email: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    init {
        validate()
    }

    private fun validate() {
        require(name.trim().length >= 2) {
            "Name must be at least 2 characters"
        }
        require(email.isValidEmail()) {
            "Invalid email format"
        }
    }

    fun updateName(newName: String) {
        this.name = newName
        this.updatedAt = LocalDateTime.now()
        validate()
    }

    fun updateEmail(newEmail: String) {
        this.email = newEmail
        this.updatedAt = LocalDateTime.now()
        validate()
    }

    companion object {
        fun create(name: String, email: String): User {
            val id = UUID.randomUUID().toString()
            return User(id, name, email)
        }
    }
}

private fun String.isValidEmail(): Boolean {
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
    return this.matches(emailRegex)
}
