package com.example.cleanarchitecture.presentation.controller

import com.example.cleanarchitecture.domain.usecase.*
import com.example.cleanarchitecture.domain.usecase.dto.CreateUserInput
import com.example.cleanarchitecture.domain.usecase.dto.UpdateUserInput
import com.example.cleanarchitecture.presentation.dto.CreateUserRequest
import com.example.cleanarchitecture.presentation.dto.UpdateUserRequest
import com.example.cleanarchitecture.presentation.dto.UserResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(
    private val createUserUseCase: CreateUserUseCase,
    private val getUserByIdUseCase: GetUserByIdUseCase,
    private val getAllUsersUseCase: GetAllUsersUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase
) {

    @PostMapping
    fun createUser(@Valid @RequestBody request: CreateUserRequest): ResponseEntity<UserResponse> {
        val input = CreateUserInput(
            name = request.name,
            email = request.email
        )
        val user = createUserUseCase.execute(input)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(UserResponse.from(user))
    }

    @GetMapping
    fun getAllUsers(): ResponseEntity<List<UserResponse>> {
        val users = getAllUsersUseCase.execute()
        val response = users.map { UserResponse.from(it) }
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}")
    fun getUserById(@PathVariable id: String): ResponseEntity<UserResponse> {
        val user = getUserByIdUseCase.execute(id)
        return ResponseEntity.ok(UserResponse.from(user))
    }

    @PutMapping("/{id}")
    fun updateUser(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateUserRequest
    ): ResponseEntity<UserResponse> {
        val input = UpdateUserInput(
            name = request.name,
            email = request.email
        )
        val user = updateUserUseCase.execute(id, input)
        return ResponseEntity.ok(UserResponse.from(user))
    }

    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id: String): ResponseEntity<Void> {
        deleteUserUseCase.execute(id)
        return ResponseEntity.noContent().build()
    }
}
