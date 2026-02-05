package com.example.cleanarchitecture.data.repository

import com.example.cleanarchitecture.data.datasource.InMemoryDataSource
import com.example.cleanarchitecture.domain.entity.User
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserRepositoryImplTest {

    private lateinit var dataSource: InMemoryDataSource
    private lateinit var userRepository: UserRepositoryImpl

    @BeforeEach
    fun setUp() {
        dataSource = InMemoryDataSource()
        userRepository = UserRepositoryImpl(dataSource)
    }

    @Test
    fun `save should store and return user`() {
        val user = User.create("홍길동", "hong@example.com")

        val saved = userRepository.save(user)

        assertEquals(user.id, saved.id)
        assertEquals("홍길동", saved.name)
    }

    @Test
    fun `findById should return user when exists`() {
        val user = User.create("홍길동", "hong@example.com")
        userRepository.save(user)

        val found = userRepository.findById(user.id)

        assertNotNull(found)
        assertEquals(user.id, found.id)
    }

    @Test
    fun `findById should return null when user does not exist`() {
        val found = userRepository.findById("non-existent-id")

        assertNull(found)
    }

    @Test
    fun `findByEmail should return user when exists`() {
        val user = User.create("홍길동", "hong@example.com")
        userRepository.save(user)

        val found = userRepository.findByEmail("hong@example.com")

        assertNotNull(found)
        assertEquals("hong@example.com", found.email)
    }

    @Test
    fun `findByEmail should return null when email does not exist`() {
        val found = userRepository.findByEmail("notexist@example.com")

        assertNull(found)
    }

    @Test
    fun `findAll should return all saved users`() {
        val user1 = User.create("홍길동", "hong@example.com")
        val user2 = User.create("김철수", "kim@example.com")
        userRepository.save(user1)
        userRepository.save(user2)

        val all = userRepository.findAll()

        assertEquals(2, all.size)
    }

    @Test
    fun `findAll should return empty list when no users`() {
        val all = userRepository.findAll()

        assertTrue(all.isEmpty())
    }

    @Test
    fun `update should modify existing user`() {
        val user = User.create("홍길동", "hong@example.com")
        userRepository.save(user)

        user.updateName("김철수")
        val updated = userRepository.update(user)

        assertEquals("김철수", updated.name)

        val found = userRepository.findById(user.id)
        assertNotNull(found)
        assertEquals("김철수", found.name)
    }

    @Test
    fun `deleteById should remove user and return true`() {
        val user = User.create("홍길동", "hong@example.com")
        userRepository.save(user)

        val result = userRepository.deleteById(user.id)

        assertTrue(result)
        assertNull(userRepository.findById(user.id))
    }

    @Test
    fun `deleteById should return false when user does not exist`() {
        val result = userRepository.deleteById("non-existent-id")

        assertTrue(!result)
    }
}
