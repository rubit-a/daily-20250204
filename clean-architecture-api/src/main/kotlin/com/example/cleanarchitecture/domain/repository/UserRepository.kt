package com.example.cleanarchitecture.domain.repository

import com.example.cleanarchitecture.domain.entity.User

interface UserRepository {
    fun save(user: User): User
    fun findById(id: String): User?
    fun findByEmail(email: String): User?
    fun findAll(): List<User>
    fun update(user: User): User
    fun deleteById(id: String): Boolean
}
