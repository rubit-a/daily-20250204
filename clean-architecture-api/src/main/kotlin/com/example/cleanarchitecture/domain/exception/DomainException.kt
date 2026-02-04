package com.example.cleanarchitecture.domain.exception

sealed class DomainException(message: String) : RuntimeException(message)

class UserNotFoundException(userId: String) : DomainException("User with id $userId not found")

class EmailAlreadyExistsException(email: String) : DomainException("Email $email already exists")

class InvalidUserDataException(message: String) : DomainException(message)
