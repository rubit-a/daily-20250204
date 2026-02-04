# Clean Architecture REST API 구현 가이드 (Kotlin/Spring)

## 🚀 시작하기

### Step 0: 프로젝트 초기화

#### Spring Initializr로 프로젝트 생성
[https://start.spring.io](https://start.spring.io)에서 다음 설정으로 생성:

- **Project**: Gradle - Kotlin
- **Language**: Kotlin
- **Spring Boot**: 3.2.x (최신 안정 버전)
- **Packaging**: Jar
- **Java**: 17 또는 21
- **Dependencies**:
  - Spring Web
  - Spring Boot DevTools (선택)
  - Validation (선택)

또는 명령줄로 생성:
```bash
curl https://start.spring.io/starter.zip \
  -d dependencies=web,devtools,validation \
  -d type=gradle-project-kotlin \
  -d language=kotlin \
  -d bootVersion=3.2.2 \
  -d baseDir=clean-architecture-api \
  -d groupId=com.example \
  -d artifactId=clean-architecture-api \
  -o clean-architecture-api.zip

unzip clean-architecture-api.zip
cd clean-architecture-api
```

### build.gradle.kts 설정
```kotlin
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("org.springframework.boot") version "3.2.2"
    id("io.spring.dependency-management") version "1.1.4"
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.spring") version "1.9.22"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    developmentOnly("org.springframework.boot:spring-boot-devtools")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.mockk:mockk:1.13.9")
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs += "-Xjsr305=strict"
        jvmTarget = "17"
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
```

### 폴더 구조 생성
```bash
mkdir -p src/main/kotlin/com/example/cleanarchitecture/{domain/{entity,repository,usecase},data/{repository,datasource},presentation/{controller,dto,exception}}
```

최종 구조:
```
src/main/kotlin/com/example/cleanarchitecture/
├── domain/
│   ├── entity/
│   ├── repository/
│   └── usecase/
├── data/
│   ├── repository/
│   └── datasource/
└── presentation/
    ├── controller/
    ├── dto/
    └── exception/
```

---

## 📝 Step 1: Domain Layer 구현

### 1.1 Entity 정의
`src/main/kotlin/com/example/cleanarchitecture/domain/entity/User.kt`

```kotlin
package com.example.cleanarchitecture.domain.entity

import java.time.LocalDateTime
import java.util.UUID

data class User(
    val id: String,
    var name: String,
    var email: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    init {
        validate()
    }

    private fun validate() {
        require(name.trim().length >= 2) {
            "Name must be at least 2 characters"
        }
        require(email.isValidEmail()) {
            "Invalid email format"
        }
    }

    private fun String.isValidEmail(): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
        return this.matches(emailRegex)
    }

    fun updateName(newName: String) {
        name = newName
        updatedAt = LocalDateTime.now()
        validate()
    }

    fun updateEmail(newEmail: String) {
        email = newEmail
        updatedAt = LocalDateTime.now()
        validate()
    }

    companion object {
        fun create(name: String, email: String): User {
            val id = UUID.randomUUID().toString()
            return User(id, name, email)
        }
    }
}
```

**핵심 포인트**:
- ✅ `data class`로 간결한 정의
- ✅ `init` 블록에서 자동 유효성 검사
- ✅ 비즈니스 규칙 포함 (이메일 형식, 이름 길이)
- ✅ 외부 의존성 없음 (순수 Kotlin)

### 1.2 Repository 인터페이스
`src/main/kotlin/com/example/cleanarchitecture/domain/repository/UserRepository.kt`

```kotlin
package com.example.cleanarchitecture.domain.repository

import com.example.cleanarchitecture.domain.entity.User

interface UserRepository {
    fun findById(id: String): User?
    fun findByEmail(email: String): User?
    fun findAll(): List<User>
    fun save(user: User): User
    fun update(user: User): User
    fun delete(id: String)
}
```

**핵심 포인트**:
- ✅ 인터페이스만 정의 (구현은 Data Layer에서)
- ✅ Domain 객체(User)만 사용
- ✅ Nullable 타입 활용 (`User?`)

### 1.3 Use Case Input/Output 정의
먼저 Use Case의 입출력 DTO를 정의합니다.

`src/main/kotlin/com/example/cleanarchitecture/domain/usecase/dto/UserUseCaseDto.kt`

```kotlin
package com.example.cleanarchitecture.domain.usecase.dto

data class CreateUserInput(
    val name: String,
    val email: String
)

data class UpdateUserInput(
    val id: String,
    val name: String?,
    val email: String?
)
```

### 1.4 Custom Exceptions
`src/main/kotlin/com/example/cleanarchitecture/domain/exception/DomainExceptions.kt`

```kotlin
package com.example.cleanarchitecture.domain.exception

class UserNotFoundException(id: String) : RuntimeException("User with id $id not found")

class EmailAlreadyExistsException(email: String) : RuntimeException("Email $email already exists")
```

### 1.5 Use Case - 사용자 생성
`src/main/kotlin/com/example/cleanarchitecture/domain/usecase/CreateUserUseCase.kt`

```kotlin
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
        // 비즈니스 규칙: 이메일 중복 검사
        userRepository.findByEmail(input.email)?.let {
            throw EmailAlreadyExistsException(input.email)
        }

        // Entity 생성
        val user = User.create(input.name, input.email)

        // 저장
        return userRepository.save(user)
    }
}
```

### 1.6 Use Case - 사용자 조회
`src/main/kotlin/com/example/cleanarchitecture/domain/usecase/GetUserUseCase.kt`

```kotlin
package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class GetUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(id: String): User {
        return userRepository.findById(id)
            ?: throw UserNotFoundException(id)
    }
}
```

### 1.7 Use Case - 전체 사용자 조회
`src/main/kotlin/com/example/cleanarchitecture/domain/usecase/GetAllUsersUseCase.kt`

```kotlin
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
```

### 1.8 Use Case - 사용자 수정
`src/main/kotlin/com/example/cleanarchitecture/domain/usecase/UpdateUserUseCase.kt`

```kotlin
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
    fun execute(input: UpdateUserInput): User {
        val user = userRepository.findById(input.id)
            ?: throw UserNotFoundException(input.id)

        // 비즈니스 규칙: 이메일 변경 시 중복 검사
        input.email?.let { newEmail ->
            if (newEmail != user.email) {
                userRepository.findByEmail(newEmail)?.let {
                    throw EmailAlreadyExistsException(newEmail)
                }
                user.updateEmail(newEmail)
            }
        }

        input.name?.let { newName ->
            user.updateName(newName)
        }

        return userRepository.update(user)
    }
}
```

### 1.9 Use Case - 사용자 삭제
`src/main/kotlin/com/example/cleanarchitecture/domain/usecase/DeleteUserUseCase.kt`

```kotlin
package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.domain.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class DeleteUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(id: String) {
        userRepository.findById(id)
            ?: throw UserNotFoundException(id)

        userRepository.delete(id)
    }
}
```

---

## 💾 Step 2: Data Layer 구현

### 2.1 In-Memory Data Source
`src/main/kotlin/com/example/cleanarchitecture/data/datasource/InMemoryDataSource.kt`

```kotlin
package com.example.cleanarchitecture.data.datasource

import com.example.cleanarchitecture.domain.entity.User
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class InMemoryDataSource {
    private val users = ConcurrentHashMap<String, User>()

    fun insert(user: User): User {
        users[user.id] = user
        return user
    }

    fun findById(id: String): User? {
        return users[id]
    }

    fun findByEmail(email: String): User? {
        return users.values.firstOrNull { it.email == email }
    }

    fun findAll(): List<User> {
        return users.values.toList()
    }

    fun update(user: User): User {
        users[user.id] = user
        return user
    }

    fun delete(id: String) {
        users.remove(id)
    }
}
```

**핵심 포인트**:
- ✅ `ConcurrentHashMap` 사용 (Thread-Safe)
- ✅ `@Component`로 Spring Bean 등록
- ✅ 실제 DB 연동 시 교체 가능

### 2.2 Repository 구현체
`src/main/kotlin/com/example/cleanarchitecture/data/repository/UserRepositoryImpl.kt`

```kotlin
package com.example.cleanarchitecture.data.repository

import com.example.cleanarchitecture.data.datasource.InMemoryDataSource
import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.repository.UserRepository
import org.springframework.stereotype.Repository

@Repository
class UserRepositoryImpl(
    private val dataSource: InMemoryDataSource
) : UserRepository {

    override fun findById(id: String): User? {
        return dataSource.findById(id)
    }

    override fun findByEmail(email: String): User? {
        return dataSource.findByEmail(email)
    }

    override fun findAll(): List<User> {
        return dataSource.findAll()
    }

    override fun save(user: User): User {
        return dataSource.insert(user)
    }

    override fun update(user: User): User {
        return dataSource.update(user)
    }

    override fun delete(id: String) {
        dataSource.delete(id)
    }
}
```

**핵심 포인트**:
- ✅ `UserRepository` 인터페이스 구현
- ✅ `@Repository` 어노테이션으로 Spring이 자동 DI
- ✅ DataSource와 통신하여 데이터 처리

---

## 🎨 Step 3: Presentation Layer 구현

### 3.1 Request/Response DTO
`src/main/kotlin/com/example/cleanarchitecture/presentation/dto/UserDto.kt`

```kotlin
package com.example.cleanarchitecture.presentation.dto

import com.example.cleanarchitecture.domain.entity.User
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class CreateUserRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2, message = "Name must be at least 2 characters")
    val name: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String
)

data class UpdateUserRequest(
    @field:Size(min = 2, message = "Name must be at least 2 characters")
    val name: String?,

    @field:Email(message = "Invalid email format")
    val email: String?
)

data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun from(user: User): UserResponse {
            return UserResponse(
                id = user.id,
                name = user.name,
                email = user.email,
                createdAt = user.createdAt,
                updatedAt = user.updatedAt
            )
        }
    }
}

data class ErrorResponse(
    val error: String,
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
```

### 3.2 Controller
`src/main/kotlin/com/example/cleanarchitecture/presentation/controller/UserController.kt`

```kotlin
package com.example.cleanarchitecture.presentation.controller

import com.example.cleanarchitecture.domain.usecase.*
import com.example.cleanarchitecture.domain.usecase.dto.CreateUserInput
import com.example.cleanarchitecture.domain.usecase.dto.UpdateUserInput
import com.example.cleanarchitecture.presentation.dto.CreateUserRequest
import com.example.cleanarchitecture.presentation.dto.UpdateUserRequest
import com.example.cleanarchitecture.presentation.dto.UserResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(
    private val createUserUseCase: CreateUserUseCase,
    private val getUserUseCase: GetUserUseCase,
    private val getAllUsersUseCase: GetAllUsersUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateUserRequest): UserResponse {
        val user = createUserUseCase.execute(
            CreateUserInput(
                name = request.name,
                email = request.email
            )
        )
        return UserResponse.from(user)
    }

    @GetMapping
    fun getAll(): List<UserResponse> {
        val users = getAllUsersUseCase.execute()
        return users.map { UserResponse.from(it) }
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: String): UserResponse {
        val user = getUserUseCase.execute(id)
        return UserResponse.from(user)
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateUserRequest
    ): UserResponse {
        val user = updateUserUseCase.execute(
            UpdateUserInput(
                id = id,
                name = request.name,
                email = request.email
            )
        )
        return UserResponse.from(user)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: String) {
        deleteUserUseCase.execute(id)
    }
}
```

### 3.3 Global Exception Handler
`src/main/kotlin/com/example/cleanarchitecture/presentation/exception/GlobalExceptionHandler.kt`

```kotlin
package com.example.cleanarchitecture.presentation.exception

import com.example.cleanarchitecture.domain.exception.EmailAlreadyExistsException
import com.example.cleanarchitecture.domain.exception.UserNotFoundException
import com.example.cleanarchitecture.presentation.dto.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            error = "NOT_FOUND",
            message = ex.message ?: "User not found"
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error)
    }

    @ExceptionHandler(EmailAlreadyExistsException::class)
    fun handleEmailAlreadyExists(ex: EmailAlreadyExistsException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            error = "CONFLICT",
            message = ex.message ?: "Email already exists"
        )
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            error = "BAD_REQUEST",
            message = ex.message ?: "Invalid request"
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationErrors(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val errors = ex.bindingResult.fieldErrors
            .map { "${it.field}: ${it.defaultMessage}" }
            .joinToString(", ")

        val error = ErrorResponse(
            error = "VALIDATION_ERROR",
            message = errors
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error)
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            error = "INTERNAL_SERVER_ERROR",
            message = "An unexpected error occurred"
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error)
    }
}
```

---

## 🚀 Step 4: 애플리케이션 설정

### 4.1 application.yml
`src/main/resources/application.yml`

```yaml
spring:
  application:
    name: clean-architecture-api

server:
  port: 8080

logging:
  level:
    com.example.cleanarchitecture: DEBUG
    org.springframework.web: INFO
```

### 4.2 Main Application
`src/main/kotlin/com/example/cleanarchitecture/CleanArchitectureApplication.kt`

```kotlin
package com.example.cleanarchitecture

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CleanArchitectureApplication

fun main(args: Array<String>) {
    runApplication<CleanArchitectureApplication>(*args)
}
```

---

## 🧪 Step 5: 테스트

### API 테스트 (REST Client / Postman / cURL)

#### 1. 사용자 생성
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "홍길동",
    "email": "hong@example.com"
  }'
```

#### 2. 전체 사용자 조회
```bash
curl http://localhost:8080/api/users
```

#### 3. 특정 사용자 조회
```bash
curl http://localhost:8080/api/users/{id}
```

#### 4. 사용자 수정
```bash
curl -X PUT http://localhost:8080/api/users/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "홍길동2",
    "email": "hong2@example.com"
  }'
```

#### 5. 사용자 삭제
```bash
curl -X DELETE http://localhost:8080/api/users/{id}
```

### 단위 테스트 예제
`src/test/kotlin/com/example/cleanarchitecture/domain/usecase/CreateUserUseCaseTest.kt`

```kotlin
package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.EmailAlreadyExistsException
import com.example.cleanarchitecture.domain.repository.UserRepository
import com.example.cleanarchitecture.domain.usecase.dto.CreateUserInput
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class CreateUserUseCaseTest {

    private val userRepository: UserRepository = mockk()
    private val createUserUseCase = CreateUserUseCase(userRepository)

    @Test
    fun `should create user when email is unique`() {
        // Given
        val input = CreateUserInput("홍길동", "hong@example.com")
        every { userRepository.findByEmail(input.email) } returns null
        every { userRepository.save(any()) } answers { firstArg() }

        // When
        val result = createUserUseCase.execute(input)

        // Then
        assertEquals(input.name, result.name)
        assertEquals(input.email, result.email)
        verify { userRepository.findByEmail(input.email) }
        verify { userRepository.save(any()) }
    }

    @Test
    fun `should throw exception when email already exists`() {
        // Given
        val input = CreateUserInput("홍길동", "hong@example.com")
        val existingUser = User.create("기존사용자", "hong@example.com")
        every { userRepository.findByEmail(input.email) } returns existingUser

        // When & Then
        assertThrows<EmailAlreadyExistsException> {
            createUserUseCase.execute(input)
        }
    }
}
```

---

## 📊 완성된 구조

```
src/main/kotlin/com/example/cleanarchitecture/
├── domain/
│   ├── entity/
│   │   └── User.kt
│   ├── repository/
│   │   └── UserRepository.kt
│   ├── usecase/
│   │   ├── dto/
│   │   │   └── UserUseCaseDto.kt
│   │   ├── CreateUserUseCase.kt
│   │   ├── GetUserUseCase.kt
│   │   ├── GetAllUsersUseCase.kt
│   │   ├── UpdateUserUseCase.kt
│   │   └── DeleteUserUseCase.kt
│   └── exception/
│       └── DomainExceptions.kt
├── data/
│   ├── datasource/
│   │   └── InMemoryDataSource.kt
│   └── repository/
│       └── UserRepositoryImpl.kt
├── presentation/
│   ├── controller/
│   │   └── UserController.kt
│   ├── dto/
│   │   └── UserDto.kt
│   └── exception/
│       └── GlobalExceptionHandler.kt
└── CleanArchitectureApplication.kt
```

---

## 🎓 학습 체크포인트

### ✅ 확인해야 할 것들
1. Domain Layer가 Spring Framework를 import하지 않는가? (UserRepository 인터페이스는 순수 Kotlin)
2. Use Case가 비즈니스 로직을 잘 캡슐화하는가?
3. Repository 인터페이스와 구현체가 분리되어 있는가?
4. Controller가 Use Case만 호출하는가? (직접 Repository 호출 X)
5. Spring DI가 자동으로 의존성을 주입하는가?

### 🚀 다음 단계
- [ ] JUnit 5 + MockK로 테스트 추가
- [ ] Spring Data JPA로 PostgreSQL 연동
- [ ] Jakarta Validation 확장
- [ ] SpringDoc OpenAPI로 API 문서화
- [ ] Docker 컨테이너화

---

## 💡 트러블슈팅

### 문제 1: Spring Bean을 찾을 수 없음
```
Consider defining a bean of type 'UserRepository' in your configuration.
```

**해결**: `UserRepositoryImpl`에 `@Repository` 어노테이션이 있는지 확인

### 문제 2: Validation이 동작하지 않음
`build.gradle.kts`에 validation 의존성 추가:
```kotlin
implementation("org.springframework.boot:spring-boot-starter-validation")
```

그리고 DTO에 `@field:` 접두사 사용:
```kotlin
@field:NotBlank(message = "Name is required")
```

### 문제 3: Kotlin data class JSON 직렬화 오류
`build.gradle.kts`에 Jackson Kotlin 모듈 추가:
```kotlin
implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
```

### 문제 4: 서버 실행 방법
```bash
# Gradle로 실행
./gradlew bootRun

# 또는 IDE에서 CleanArchitectureApplication의 main() 실행
```

---

## 🎯 핵심 요약

### Kotlin의 장점
- **간결성**: TypeScript 대비 보일러플레이트 코드 감소
- **Null Safety**: `User?` vs `User` - NPE 자동 방지
- **Data Class**: `equals()`, `hashCode()`, `toString()` 자동 생성
- **Extension Function**: `String.isValidEmail()` 같은 확장 함수

### Spring Boot의 장점
- **자동 DI**: `@Service`, `@Repository`만으로 의존성 주입
- **검증**: Jakarta Validation으로 DTO 자동 검증
- **예외 처리**: `@RestControllerAdvice`로 전역 예외 처리
- **개발 편의**: Spring Boot DevTools로 자동 재시작

Clean Architecture를 Kotlin/Spring으로 구현하면 **타입 안정성**과 **생산성**을 모두 얻을 수 있습니다! 🚀
