package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class GetUserByIdUseCaseTest {

    private val userRepository: UserRepository = mockk()
    private val getUserByIdUseCase = GetUserByIdUseCase(userRepository)

    @Test
    fun `execute should return user when user exists`() {
        // Given
        val mockUser = User.create("홍길동", "hong@example.com")

        // mockUser.id 라는 특정 값으로 호출될 때만 mockUser를 반환
        // 다른 id로 호출하면 이 stubbing은 매칭되지 않아 에러 발생
        every { userRepository.findById(mockUser.id) } returns mockUser

        // When
        val result = getUserByIdUseCase.execute(mockUser.id)

        // Then
        assertNotNull(result)
        assertEquals("홍길동", result.name)
        assertEquals("hong@example.com", result.email)
        verify(exactly = 1) { userRepository.findById(mockUser.id) }
    }

    @Test
    fun `execute should throw UserNotFoundException when user does not exist`() {
        // Given
        val userId = "non-existent-id"

        // null을 반환하도록 설정 → 사용자가 존재하지 않는 상황
        every { userRepository.findById(userId) } returns null

        // When & Then
        // UseCase 내부에서 Elvis 연산자(?:)로 null일 때 예외를 던지는 로직을 검증
        assertThrows<UserNotFoundException> {
            getUserByIdUseCase.execute(userId)
        }

        verify(exactly = 1) { userRepository.findById(userId) }
    }
}
