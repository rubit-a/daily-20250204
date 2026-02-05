package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class DeleteUserUseCaseTest {

    private val userRepository: UserRepository = mockk()
    private val deleteUserUseCase = DeleteUserUseCase(userRepository)

    @Test
    fun `execute should delete user when user exists`() {
        // Given
        val existingUser = User.create("홍길동", "hong@example.com")
        val userId = existingUser.id

        every { userRepository.findById(userId) } returns existingUser
        every { userRepository.deleteById(userId) } returns true

        // When
        deleteUserUseCase.execute(userId)

        // Then
        // 반환값이 없는(Unit) 메서드도 verify로 호출 여부를 검증할 수 있다
        verify(exactly = 1) { userRepository.findById(userId) }
        verify(exactly = 1) { userRepository.deleteById(userId) }
    }

    @Test
    fun `execute should throw UserNotFoundException when user does not exist`() {
        // Given
        val userId = "non-existent-id"

        every { userRepository.findById(userId) } returns null
        // deleteById에 대한 stubbing이 없다
        // → 존재하지 않는 사용자면 findById 이후 예외가 발생하여 deleteById까지 도달하지 않음

        // When & Then
        assertThrows<UserNotFoundException> {
            deleteUserUseCase.execute(userId)
        }

        verify(exactly = 1) { userRepository.findById(userId) }
        // deleteById가 호출되지 않았음을 검증
        verify(exactly = 0) { userRepository.deleteById(any()) }
    }
}
