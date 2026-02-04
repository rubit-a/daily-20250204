package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.EmailAlreadyExistsException
import com.example.cleanarchitecture.domain.repository.UserRepository
import com.example.cleanarchitecture.domain.usecase.dto.CreateUserInput
import org.springframework.stereotype.Service

@Service
class CreateUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(input: CreateUserInput): User {
        // 이메일 중복 검사
        userRepository.findByEmail(input.email)?.let {
            throw EmailAlreadyExistsException(input.email)
        }

        // User 엔티티 생성
        val user = User.create(input.name, input.email)

        // Repository를 통해 저장
        return userRepository.save(user)
    }
}
