package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.EmailAlreadyExistsException
import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import com.example.cleanarchitecture.domain.usecase.dto.UpdateUserInput
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class UpdateUserUseCaseTest {

    private val userRepository: UserRepository = mockk()
    private val updateUserUseCase = UpdateUserUseCase(userRepository)

    @Test
    fun `execute should update user name and email`() {
        // Given
        val existingUser = User.create("홍길동", "hong@example.com")
        val userId = existingUser.id
        val input = UpdateUserInput("김철수", "kim@example.com")

        every { userRepository.findById(userId) } returns existingUser
        every { userRepository.findByEmail("kim@example.com") } returns null

        // answers { firstArg() } : 메서드의 첫 번째 인자를 그대로 반환
        // update(user)가 호출되면 전달받은 user 객체를 그대로 돌려준다
        // 이렇게 하면 UseCase 내부에서 Entity를 수정한 결과가 그대로 반환된다
        every { userRepository.update(any()) } answers { firstArg() }

        // When
        val result = updateUserUseCase.execute(userId, input)

        // Then
        assertNotNull(result)
        assertEquals("김철수", result.name)
        assertEquals("kim@example.com", result.email)

        // verify { ... } : exactly를 생략하면 "최소 1번 호출되었는지" 검증 (기본값)
        verify { userRepository.update(any()) }
    }

    @Test
    fun `execute should allow update when email is unchanged`() {
        // Given
        val existingUser = User.create("홍길동", "hong@example.com")
        val userId = existingUser.id
        val input = UpdateUserInput("김철수", "hong@example.com") // 같은 이메일

        every { userRepository.findById(userId) } returns existingUser
        every { userRepository.update(any()) } answers { firstArg() }
        // findByEmail에 대한 stubbing이 없다
        // → 이메일이 같으면 findByEmail이 호출되지 않으므로 stubbing이 불필요
        // → 만약 호출되면 MockK가 "no answer found" 에러를 발생시킨다

        // When
        val result = updateUserUseCase.execute(userId, input)

        // Then
        assertEquals("김철수", result.name)
        assertEquals("hong@example.com", result.email)

        // any() : 인자 값에 관계없이 해당 메서드가 호출되었는지 확인
        // "어떤 이메일로든 findByEmail이 호출되지 않았다"를 검증
        verify(exactly = 0) { userRepository.findByEmail(any()) }
    }

    @Test
    fun `execute should throw UserNotFoundException when user does not exist`() {
        // Given
        val userId = "non-existent-id"
        val input = UpdateUserInput("김철수", "kim@example.com")

        every { userRepository.findById(userId) } returns null

        // When & Then
        assertThrows<UserNotFoundException> {
            updateUserUseCase.execute(userId, input)
        }

        // 사용자가 없으면 update까지 도달하지 않으므로 호출 횟수 0을 검증
        verify(exactly = 0) { userRepository.update(any()) }
    }

    @Test
    fun `execute should throw EmailAlreadyExistsException when new email belongs to another user`() {
        // Given
        val existingUser = User.create("홍길동", "hong@example.com")
        val anotherUser = User.create("이영희", "kim@example.com")
        val userId = existingUser.id
        val input = UpdateUserInput("홍길동", "kim@example.com")

        every { userRepository.findById(userId) } returns existingUser
        // 다른 사용자가 이미 그 이메일을 사용 중인 상황
        every { userRepository.findByEmail("kim@example.com") } returns anotherUser

        // When & Then
        assertThrows<EmailAlreadyExistsException> {
            updateUserUseCase.execute(userId, input)
        }

        verify(exactly = 0) { userRepository.update(any()) }
    }
}
