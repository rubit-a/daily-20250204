package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetAllUsersUseCaseTest {

    private val userRepository: UserRepository = mockk()
    private val getAllUsersUseCase = GetAllUsersUseCase(userRepository)

    @Test
    fun `execute should return all users`() {
        // Given
        val user1 = User.create("홍길동", "hong@example.com")
        val user2 = User.create("김철수", "kim@example.com")

        // returns 뒤에 List를 반환할 수도 있다
        every { userRepository.findAll() } returns listOf(user1, user2)

        // When
        val result = getAllUsersUseCase.execute()

        // Then
        assertEquals(2, result.size)
        assertEquals("홍길동", result[0].name)
        assertEquals("김철수", result[1].name)
        verify(exactly = 1) { userRepository.findAll() }
    }

    @Test
    fun `execute should return empty list when no users exist`() {
        // Given
        every { userRepository.findAll() } returns emptyList()

        // When
        val result = getAllUsersUseCase.execute()

        // Then
        assertTrue(result.isEmpty())
        verify(exactly = 1) { userRepository.findAll() }
    }
}
