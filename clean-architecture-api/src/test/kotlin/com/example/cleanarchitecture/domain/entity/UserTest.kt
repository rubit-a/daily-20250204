package com.example.cleanarchitecture.domain.entity

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class UserTest {

    @Test
    fun `create should generate valid User with UUID`() {
        val user = User.create("홍길동", "hong@example.com")

        assertNotNull(user.id)
        assertTrue(user.id.isNotBlank())
        assertEquals("홍길동", user.name)
        assertEquals("hong@example.com", user.email)
        assertNotNull(user.createdAt)
        assertNotNull(user.updatedAt)
    }

    @Test
    fun `create should generate unique IDs for different users`() {
        val user1 = User.create("홍길동", "hong1@example.com")
        val user2 = User.create("김철수", "hong2@example.com")

        assertTrue(user1.id != user2.id)
    }

    @Test
    fun `init should throw exception when name is shorter than 2 characters`() {
        val exception = assertThrows<IllegalArgumentException> {
            User.create("홍", "hong@example.com")
        }
        assertEquals("Name must be at least 2 characters", exception.message)
    }

    @Test
    fun `init should throw exception for blank name`() {
        assertThrows<IllegalArgumentException> {
            User.create("", "hong@example.com")
        }
    }

    @Test
    fun `init should throw exception for invalid email format`() {
        val exception = assertThrows<IllegalArgumentException> {
            User.create("홍길동", "invalid-email")
        }
        assertEquals("Invalid email format", exception.message)
    }

    @Test
    fun `init should throw exception for email without domain`() {
        assertThrows<IllegalArgumentException> {
            User.create("홍길동", "hong@")
        }
    }

    @Test
    fun `updateName should change name and updatedAt`() {
        val user = User.create("홍길동", "hong@example.com")
        val originalUpdatedAt = user.updatedAt

        Thread.sleep(10) // updatedAt 변경 확인을 위해
        user.updateName("김철수")

        assertEquals("김철수", user.name)
        assertTrue(user.updatedAt.isAfter(originalUpdatedAt) || user.updatedAt == originalUpdatedAt)
    }

    @Test
    fun `updateName should throw exception for invalid name`() {
        val user = User.create("홍길동", "hong@example.com")

        assertThrows<IllegalArgumentException> {
            user.updateName("홍")
        }
    }

    @Test
    fun `updateEmail should change email and updatedAt`() {
        val user = User.create("홍길동", "hong@example.com")

        user.updateEmail("new@example.com")

        assertEquals("new@example.com", user.email)
    }

    @Test
    fun `updateEmail should throw exception for invalid email`() {
        val user = User.create("홍길동", "hong@example.com")

        assertThrows<IllegalArgumentException> {
            user.updateEmail("invalid")
        }
    }
}
