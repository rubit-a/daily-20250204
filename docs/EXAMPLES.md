# Kotlin/Spring Clean Architecture 코드 예제 빠른 참조

> 💡 상세한 설명은 [GUIDE.md](./GUIDE.md)를 참조하세요. 이 문서는 빠른 코드 참조용입니다.

## 🏗️ 프로젝트 구조

```
src/main/kotlin/com/example/cleanarchitecture/
├── domain/                          # 비즈니스 핵심
│   ├── entity/User.kt
│   ├── repository/UserRepository.kt (인터페이스)
│   ├── usecase/
│   │   ├── CreateUserUseCase.kt
│   │   ├── GetUserUseCase.kt
│   │   ├── UpdateUserUseCase.kt
│   │   └── DeleteUserUseCase.kt
│   └── exception/DomainExceptions.kt
├── data/                            # 데이터 접근
│   ├── datasource/InMemoryDataSource.kt
│   └── repository/UserRepositoryImpl.kt
└── presentation/                    # API 레이어
    ├── controller/UserController.kt
    ├── dto/UserDto.kt
    └── exception/GlobalExceptionHandler.kt
```

---

## 1️⃣ Domain Layer (비즈니스 로직)

### Entity
```kotlin
// domain/entity/User.kt
data class User(
    val id: String,
    var name: String,
    var email: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    init { validate() }

    private fun validate() {
        require(name.length >= 2) { "Name must be at least 2 characters" }
        require(email.contains("@")) { "Invalid email format" }
    }

    fun updateEmail(newEmail: String) {
        email = newEmail
        updatedAt = LocalDateTime.now()
        validate()
    }

    companion object {
        fun create(name: String, email: String) = User(UUID.randomUUID().toString(), name, email)
    }
}
```

### Repository Interface
```kotlin
// domain/repository/UserRepository.kt
interface UserRepository {
    fun findById(id: String): User?
    fun findByEmail(email: String): User?
    fun findAll(): List<User>
    fun save(user: User): User
    fun update(user: User): User
    fun delete(id: String)
}
```

### Use Case
```kotlin
// domain/usecase/CreateUserUseCase.kt
@Service
class CreateUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(input: CreateUserInput): User {
        userRepository.findByEmail(input.email)?.let {
            throw EmailAlreadyExistsException(input.email)
        }

        val user = User.create(input.name, input.email)
        return userRepository.save(user)
    }
}
```

---

## 2️⃣ Data Layer (데이터 접근)

### Data Source
```kotlin
// data/datasource/InMemoryDataSource.kt
@Component
class InMemoryDataSource {
    private val users = ConcurrentHashMap<String, User>()

    fun insert(user: User): User {
        users[user.id] = user
        return user
    }

    fun findById(id: String): User? = users[id]
    fun findByEmail(email: String): User? = users.values.firstOrNull { it.email == email }
    fun findAll(): List<User> = users.values.toList()
}
```

### Repository Implementation
```kotlin
// data/repository/UserRepositoryImpl.kt
@Repository
class UserRepositoryImpl(
    private val dataSource: InMemoryDataSource
) : UserRepository {
    override fun findById(id: String) = dataSource.findById(id)
    override fun save(user: User) = dataSource.insert(user)
    // ... 다른 메서드
}
```

---

## 3️⃣ Presentation Layer (API)

### DTO
```kotlin
// presentation/dto/UserDto.kt
data class CreateUserRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2)
    val name: String,

    @field:Email(message = "Invalid email")
    val email: String
)

data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun from(user: User) = UserResponse(
            user.id, user.name, user.email, user.createdAt, user.updatedAt
        )
    }
}
```

### Controller
```kotlin
// presentation/controller/UserController.kt
@RestController
@RequestMapping("/api/users")
class UserController(
    private val createUserUseCase: CreateUserUseCase,
    private val getAllUsersUseCase: GetAllUsersUseCase
    // ... 다른 Use Cases
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateUserRequest): UserResponse {
        val user = createUserUseCase.execute(
            CreateUserInput(request.name, request.email)
        )
        return UserResponse.from(user)
    }

    @GetMapping
    fun getAll(): List<UserResponse> {
        return getAllUsersUseCase.execute().map { UserResponse.from(it) }
    }
}
```

### Exception Handler
```kotlin
// presentation/exception/GlobalExceptionHandler.kt
@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse("NOT_FOUND", ex.message ?: "User not found"))
    }

    @ExceptionHandler(EmailAlreadyExistsException::class)
    fun handleEmailExists(ex: EmailAlreadyExistsException): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ErrorResponse("CONFLICT", ex.message ?: "Email exists"))
    }
}
```

---

## 4️⃣ Configuration

### build.gradle.kts
```kotlin
plugins {
    id("org.springframework.boot") version "3.2.2"
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.spring") version "1.9.22"
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.mockk:mockk:1.13.9")
}
```

### application.yml
```yaml
spring:
  application:
    name: clean-architecture-api

server:
  port: 8080
```

### Main Application
```kotlin
@SpringBootApplication
class CleanArchitectureApplication

fun main(args: Array<String>) {
    runApplication<CleanArchitectureApplication>(*args)
}
```

---

## 5️⃣ API 테스트

### HTTP 요청 예제

```bash
# 사용자 생성
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"홍길동","email":"hong@example.com"}'

# 응답 예시
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "name": "홍길동",
  "email": "hong@example.com",
  "createdAt": "2025-02-04T10:30:00",
  "updatedAt": "2025-02-04T10:30:00"
}

# 전체 조회
curl http://localhost:8080/api/users

# 특정 사용자 조회
curl http://localhost:8080/api/users/123e4567-e89b-12d3-a456-426614174000

# 사용자 수정
curl -X PUT http://localhost:8080/api/users/123e4567-e89b-12d3-a456-426614174000 \
  -H "Content-Type: application/json" \
  -d '{"name":"홍길동2"}'

# 사용자 삭제
curl -X DELETE http://localhost:8080/api/users/123e4567-e89b-12d3-a456-426614174000
```

### 에러 응답 예시

```json
// 404 Not Found
{
  "error": "NOT_FOUND",
  "message": "User with id xxx not found",
  "timestamp": "2025-02-04T10:30:00"
}

// 409 Conflict
{
  "error": "CONFLICT",
  "message": "Email hong@example.com already exists",
  "timestamp": "2025-02-04T10:30:00"
}

// 400 Bad Request (Validation)
{
  "error": "VALIDATION_ERROR",
  "message": "name: Name must be at least 2 characters, email: Invalid email format",
  "timestamp": "2025-02-04T10:30:00"
}
```

---

## 6️⃣ 단위 테스트 예제

```kotlin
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
        verify { userRepository.save(any()) }
    }

    @Test
    fun `should throw exception when email already exists`() {
        // Given
        val input = CreateUserInput("홍길동", "hong@example.com")
        every { userRepository.findByEmail(input.email) } returns User.create("기존", "hong@example.com")

        // When & Then
        assertThrows<EmailAlreadyExistsException> {
            createUserUseCase.execute(input)
        }
    }
}
```

---

## 🎯 핵심 패턴 요약

### 의존성 방향
```
Presentation → Domain ← Data
     ↓           ↑
  Spring      순수 Kotlin
```

### 레이어별 특징

| 레이어 | 역할 | 의존성 | 주요 어노테이션 |
|--------|------|--------|----------------|
| Domain | 비즈니스 로직 | 없음 (순수 Kotlin) | `@Service` (Use Case만) |
| Data | 데이터 접근 | Domain 인터페이스 구현 | `@Repository`, `@Component` |
| Presentation | API 통신 | Domain Use Case 호출 | `@RestController`, `@RequestMapping` |

### Kotlin 활용 포인트

```kotlin
// 1. Data Class - 간결한 엔티티
data class User(val id: String, var name: String)

// 2. Null Safety - NPE 방지
fun findById(id: String): User?  // nullable 타입
userRepository.findById(id) ?: throw UserNotFoundException(id)

// 3. Extension Function - 유틸리티
private fun String.isValidEmail() = this.matches("...".toRegex())

// 4. Let, Also, Apply 활용
userRepository.findByEmail(email)?.let { throw EmailAlreadyExistsException() }

// 5. Companion Object - 팩토리 메서드
companion object {
    fun create(name: String, email: String) = User(UUID.randomUUID().toString(), name, email)
}
```

---

## 🚀 실행 방법

```bash
# 1. 프로젝트 생성 (Spring Initializr)
curl https://start.spring.io/starter.zip \
  -d dependencies=web,validation \
  -d type=gradle-project-kotlin \
  -d language=kotlin \
  -o clean-architecture-api.zip

# 2. 압축 해제 및 이동
unzip clean-architecture-api.zip
cd clean-architecture-api

# 3. 코드 작성 (GUIDE.md 참조)

# 4. 실행
./gradlew bootRun

# 5. 테스트
curl http://localhost:8080/api/users
```

---

## 📚 더 보기

- **상세 구현 가이드**: [GUIDE.md](./GUIDE.md)
- **이론 및 개념**: [ARCHITECTURE.md](./ARCHITECTURE.md)
- **구현 체크리스트**: [CHECKLIST.md](./CHECKLIST.md)
- **과제 개요**: [README.md](../README.md)

---

## 💡 자주 묻는 질문

### Q1: Domain Layer에서 @Service를 사용해도 되나요?
**A**: Use Case에만 `@Service`를 사용합니다. Repository 인터페이스는 순수 Kotlin으로 작성합니다.

```kotlin
// ✅ 올바름
interface UserRepository { ... }  // 어노테이션 없음

@Service  // Spring DI를 위해 필요
class CreateUserUseCase(private val userRepository: UserRepository) { ... }

// ❌ 잘못됨
@Component
interface UserRepository { ... }  // 인터페이스에 어노테이션 불필요
```

### Q2: Data class의 var vs val 언제 사용?
**A**:
- `val` (불변): id, createdAt 등 변경되지 않는 필드
- `var` (가변): name, email 등 업데이트 가능한 필드

```kotlin
data class User(
    val id: String,        // 불변
    var name: String,      // 가변
    var email: String,     // 가변
    val createdAt: LocalDateTime  // 불변
)
```

### Q3: Spring Data JPA로 어떻게 전환하나요?
**A**:
1. `build.gradle.kts`에 JPA 의존성 추가
2. `UserJpaRepository` 인터페이스 생성 (JpaRepository 상속)
3. `UserRepositoryImpl`이 `UserJpaRepository`를 사용하도록 변경
4. Domain Entity는 그대로 유지! (JPA Entity는 별도 생성)

자세한 내용은 Day 2 과제를 참조하세요! 🚀
