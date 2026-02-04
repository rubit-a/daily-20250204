package com.example.cleanarchitecture.data.datasource

import com.example.cleanarchitecture.domain.entity.User
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class InMemoryDataSource {
    private val users: MutableMap<String, User> = ConcurrentHashMap()

    fun save(user: User): User {
        users[user.id] = user
        return user
    }

    fun findById(id: String): User? {
        return users[id]
    }

    fun findByEmail(email: String): User? {
        return users.values.firstOrNull { it.email == email }
    }

    fun findAll(): List<User> {
        return users.values.toList()
    }

    fun update(user: User): User {
        users[user.id] = user
        return user
    }

    fun deleteById(id: String): Boolean {
        return users.remove(id) != null
    }
}
