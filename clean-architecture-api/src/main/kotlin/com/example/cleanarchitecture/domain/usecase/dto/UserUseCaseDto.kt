package com.example.cleanarchitecture.domain.usecase.dto

data class CreateUserInput(
    val name: String,
    val email: String
)

data class UpdateUserInput(
    val name: String,
    val email: String
)
