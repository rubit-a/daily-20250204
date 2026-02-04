package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class GetAllUsersUseCase(
    private val userRepository: UserRepository
) {
    fun execute(): List<User> {
        return userRepository.findAll()
    }
}
