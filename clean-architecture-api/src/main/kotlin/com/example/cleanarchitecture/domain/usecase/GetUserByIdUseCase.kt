package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class GetUserByIdUseCase(
    private val userRepository: UserRepository
) {
    fun execute(userId: String): User {
        // Elvis operator 활용
        return userRepository.findById(userId)
            ?: throw UserNotFoundException(userId)
    }
}
