package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class DeleteUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(userId: String) {
        // 사용자 존재 확인
        val user = userRepository.findById(userId)
            ?: throw UserNotFoundException(userId)

        // Repository를 통해 삭제
        userRepository.deleteById(userId)
    }
}
