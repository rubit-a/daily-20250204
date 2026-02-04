package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.EmailAlreadyExistsException
import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import com.example.cleanarchitecture.domain.usecase.dto.UpdateUserInput
import org.springframework.stereotype.Service

@Service
class UpdateUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(userId: String, input: UpdateUserInput): User {
        // 사용자 존재 확인
        val user = userRepository.findById(userId)
            ?: throw UserNotFoundException(userId)

        // 이메일 변경 시 중복 검사
        if (user.email != input.email) {
            userRepository.findByEmail(input.email)?.let {
                if (it.id != userId) {
                    throw EmailAlreadyExistsException(input.email)
                }
            }
        }

        // Entity의 update 메서드 사용
        user.updateName(input.name)
        user.updateEmail(input.email)

        // Repository를 통해 저장
        return userRepository.update(user)
    }
}
