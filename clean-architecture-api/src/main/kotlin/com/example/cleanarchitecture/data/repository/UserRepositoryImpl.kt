package com.example.cleanarchitecture.data.repository

import com.example.cleanarchitecture.data.datasource.InMemoryDataSource
import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.repository.UserRepository
import org.springframework.stereotype.Repository

@Repository
class UserRepositoryImpl(
    private val dataSource: InMemoryDataSource
) : UserRepository {

    override fun save(user: User): User {
        return dataSource.save(user)
    }

    override fun findById(id: String): User? {
        return dataSource.findById(id)
    }

    override fun findByEmail(email: String): User? {
        return dataSource.findByEmail(email)
    }

    override fun findAll(): List<User> {
        return dataSource.findAll()
    }

    override fun update(user: User): User {
        return dataSource.update(user)
    }

    override fun deleteById(id: String): Boolean {
        return dataSource.deleteById(id)
    }
}
