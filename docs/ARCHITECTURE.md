# Clean Architecture 완전 가이드 (Kotlin/Spring 버전)

## 📖 Clean Architecture란?

Robert C. Martin(Uncle Bob)이 제안한 소프트웨어 아키텍처 패턴으로, **비즈니스 로직을 외부 요소(프레임워크, DB, UI)로부터 독립**시키는 것이 핵심입니다.

### 핵심 철학
> "프레임워크는 도구일 뿐, 아키텍처가 되어서는 안 된다"

## 🎯 Clean Architecture의 목표

### 1. 프레임워크 독립성
- Spring Boot를 Ktor로 바꿔도 비즈니스 로직은 그대로
- 프레임워크는 교체 가능한 플러그인

### 2. 테스트 용이성
- UI, DB 없이도 비즈니스 로직 테스트 가능
- Mock 객체로 쉽게 테스트

### 3. UI 독립성
- 같은 비즈니스 로직을 REST API, GraphQL, CLI에서 재사용
- UI 변경이 비즈니스 로직에 영향 없음

### 4. 데이터베이스 독립성
- PostgreSQL → MongoDB 변경이 쉬움
- 비즈니스 로직은 DB를 모름

### 5. 외부 에이전시 독립성
- 외부 API, 서비스 변경에 강함
- 비즈니스 규칙은 외부 세계를 모름

## 🏛️ 레이어 구조

### 의존성 규칙 (The Dependency Rule)
```
┌─────────────────────────────────────────┐
│         Presentation Layer              │  ← 외부 세계
│   (Controllers, DTOs, Exception)        │
└──────────────────┬──────────────────────┘
                   │ depends on
                   ↓
┌─────────────────────────────────────────┐
│            Data Layer                   │
│  (Repository Impl, Data Sources)        │
└──────────────────┬──────────────────────┘
                   │ implements
                   ↓
┌─────────────────────────────────────────┐
│           Domain Layer                  │  ← 비즈니스 핵심
│  (Entities, Use Cases, Repository       │
│            Interfaces)                  │
└─────────────────────────────────────────┘
```

**핵심 규칙**: 화살표는 항상 안쪽(Domain)으로만 향함!

### 1. Domain Layer (가장 안쪽)
**책임**: 순수한 비즈니스 로직
**의존성**: 없음 (어떤 레이어도 의존하지 않음)

```
domain/
├── entity/             # 비즈니스 객체
│   └── User.kt        # User 엔티티
├── repository/        # 인터페이스만 (구현 X)
│   └── UserRepository.kt
└── usecase/           # 비즈니스 유스케이스
    ├── CreateUserUseCase.kt
    ├── GetUserUseCase.kt
    └── UpdateUserUseCase.kt
```

**특징**:
- Kotlin, 순수 함수/클래스만 사용
- Spring, JPA, 외부 라이브러리 import 금지
- 비즈니스 규칙만 포함

### 2. Data Layer
**책임**: 데이터 접근 및 저장
**의존성**: Domain Layer의 인터페이스 구현

```
data/
├── repository/              # Repository 구현체
│   └── UserRepositoryImpl.kt
└── datasource/             # 실제 데이터 소스
    ├── InMemoryDataSource.kt
    └── JpaDataSource.kt
```

**특징**:
- Domain의 Repository 인터페이스를 구현
- DB, API 등 외부 데이터 소스와 통신
- Spring Data JPA, ORM 사용 가능

### 3. Presentation Layer (가장 바깥쪽)
**책임**: 외부와의 통신 (HTTP, CLI, GraphQL 등)
**의존성**: Domain Layer의 Use Cases만 사용

```
presentation/
├── controller/         # 요청 처리
│   └── UserController.kt
├── dto/               # 데이터 전송 객체
│   ├── CreateUserRequest.kt
│   └── UserResponse.kt
└── exception/         # 전역 예외 핸들러
    └── GlobalExceptionHandler.kt
```

**특징**:
- HTTP 요청/응답 처리
- 유효성 검사
- Use Case 호출 및 결과 반환
- Spring MVC, WebFlux 등 프레임워크 사용

## 🔄 데이터 흐름

### 요청 처리 흐름
```
1. HTTP Request
   ↓
2. @RestController → UserController (Presentation)
   ↓
3. Controller → Use Case (Domain)
   ↓
4. Use Case → Repository Interface (Domain)
   ↓
5. Repository Impl → Data Source (Data)
   ↓
6. Database
   ↓
7. Data Source → Repository Impl
   ↓
8. Repository → Use Case
   ↓
9. Use Case → Controller
   ↓
10. Controller → HTTP Response
```

### 구체적 예시: 사용자 생성
```kotlin
// 1. HTTP POST /api/users
// 2. UserController가 요청 받음

// 3. Controller가 Use Case 호출
@RestController
@RequestMapping("/api/users")
class UserController(
    private val createUserUseCase: CreateUserUseCase
) {
    @PostMapping
    fun create(@RequestBody request: CreateUserRequest): UserResponse {
        val user = createUserUseCase.execute(
            CreateUserInput(
                name = request.name,
                email = request.email
            )
        )
        return UserResponse.from(user)
    }
}

// 4. Use Case가 비즈니스 로직 실행
@Service
class CreateUserUseCase(
    private val userRepository: UserRepository  // 인터페이스만 의존
) {
    fun execute(input: CreateUserInput): User {
        // 비즈니스 규칙: 이메일 중복 검사
        userRepository.findByEmail(input.email)?.let {
            throw IllegalArgumentException("Email already exists")
        }

        // Entity 생성
        val user = User.create(input.name, input.email)

        // 5. Repository 인터페이스 호출
        return userRepository.save(user)
    }
}

// 6-7. Repository 구현체가 DB 저장
@Repository
class UserRepositoryImpl(
    private val dataSource: InMemoryDataSource
) : UserRepository {
    override fun save(user: User): User {
        return dataSource.insert(user)
    }
}
```

## 💉 의존성 주입 (Dependency Injection)

### 왜 필요한가?
- Domain이 구체적인 구현을 모르게 하기 위해
- 테스트 시 Mock 객체로 교체하기 위해

### Spring의 자동 DI
```kotlin
// Domain Layer - 인터페이스만
interface UserRepository {
    fun findById(id: String): User?
    fun save(user: User): User
}

// Use Case는 인터페이스만 의존
@Service  // Spring이 자동으로 DI
class CreateUserUseCase(
    private val userRepository: UserRepository  // 인터페이스 주입
) {
    fun execute(input: CreateUserInput): User {
        // userRepository는 인터페이스만 알고 구현체는 모름
        return userRepository.save(User.create(input))
    }
}

// Data Layer - 구현체
@Repository  // Spring이 자동으로 Bean 등록
class UserRepositoryImpl(
    private val dataSource: InMemoryDataSource
) : UserRepository {
    override fun save(user: User): User {
        return dataSource.insert(user)
    }
}
```

**Spring DI의 장점**:
- `@Service`, `@Repository` 어노테이션만으로 자동 연결
- 별도 DI Container 설정 불필요
- Constructor Injection 권장 (불변성 보장)

## 🔑 핵심 패턴

### 1. Repository Pattern
**목적**: 데이터 접근 추상화

```kotlin
// Domain Layer - 인터페이스만
interface UserRepository {
    fun findById(id: String): User?
    fun findByEmail(email: String): User?
    fun findAll(): List<User>
    fun save(user: User): User
    fun delete(id: String)
}

// Data Layer - In-Memory 구현체
@Repository
class InMemoryUserRepository : UserRepository {
    private val users = mutableMapOf<String, User>()

    override fun findById(id: String): User? = users[id]

    override fun save(user: User): User {
        users[user.id] = user
        return user
    }
    // ... 다른 메서드
}

// Data Layer - JPA 구현체 (나중에 교체 가능)
@Repository
class JpaUserRepository(
    private val jpaRepository: UserJpaRepository
) : UserRepository {
    override fun save(user: User): User {
        val entity = UserEntity.from(user)
        return jpaRepository.save(entity).toDomain()
    }
    // ... 다른 메서드
}
```

**장점**:
- DB를 In-Memory → JPA로 바꿔도 Use Case는 변경 없음
- 테스트 시 Mock Repository로 교체 가능

### 2. Use Case Pattern
**목적**: 하나의 비즈니스 액션을 하나의 클래스로

```kotlin
// ❌ 잘못된 예: Controller에 비즈니스 로직
@RestController
class UserController(
    private val jdbcTemplate: JdbcTemplate
) {
    @PostMapping("/users")
    fun create(@RequestBody request: CreateUserRequest): UserResponse {
        val existing = jdbcTemplate.queryForObject(
            "SELECT * FROM users WHERE email = ?",
            UserRowMapper(),
            request.email
        )
        if (existing != null) {
            throw IllegalArgumentException("Email exists")
        }

        val user = jdbcTemplate.update("INSERT INTO users...")
        return UserResponse.from(user)
    }
}

// ✅ 올바른 예: Use Case로 분리
@Service
class CreateUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(input: CreateUserInput): User {
        // 비즈니스 규칙
        userRepository.findByEmail(input.email)?.let {
            throw EmailAlreadyExistsException()
        }

        val user = User.create(input.name, input.email)
        return userRepository.save(user)
    }
}

@RestController
class UserController(
    private val createUserUseCase: CreateUserUseCase
) {
    @PostMapping("/users")
    fun create(@RequestBody request: CreateUserRequest): UserResponse {
        val user = createUserUseCase.execute(
            CreateUserInput(request.name, request.email)
        )
        return UserResponse.from(user)
    }
}
```

**장점**:
- 비즈니스 로직을 여러 곳에서 재사용 (REST, GraphQL, CLI)
- 테스트가 쉬움 (HTTP 없이 Use Case만 테스트)
- 단일 책임 원칙 준수

### 3. Entity Pattern
**목적**: 비즈니스 규칙을 담는 객체

```kotlin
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
        require(name.length >= 2) { "Name must be at least 2 characters" }
        require(email.contains("@")) { "Invalid email format" }
    }

    // 비즈니스 로직
    fun updateEmail(newEmail: String) {
        if (newEmail == this.email) return
        this.email = newEmail
        this.updatedAt = LocalDateTime.now()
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

**Kotlin의 장점**:
- `data class`로 간결한 엔티티 정의
- `init` 블록으로 생성 시 자동 유효성 검사
- `companion object`로 팩토리 메서드

## ❌ 흔한 실수

### 1. Domain이 Framework에 의존
```kotlin
// ❌ 잘못됨
import org.springframework.web.bind.annotation.*

@Service
class CreateUserUseCase {
    fun execute(request: HttpServletRequest): ResponseEntity<User> { ... }
}

// ✅ 올바름
@Service
class CreateUserUseCase {
    fun execute(input: CreateUserInput): User { ... }
}
```

### 2. Use Case에서 직접 DB 접근
```kotlin
// ❌ 잘못됨
@Service
class CreateUserUseCase(
    private val jdbcTemplate: JdbcTemplate
) {
    fun execute(input: CreateUserInput): User {
        return jdbcTemplate.update("INSERT INTO users...")
    }
}

// ✅ 올바름
@Service
class CreateUserUseCase(
    private val userRepository: UserRepository
) {
    fun execute(input: CreateUserInput): User {
        return userRepository.save(User.create(input.name, input.email))
    }
}
```

### 3. 순환 의존성
```kotlin
// ❌ 잘못됨
// Domain이 Data를 import
import com.example.data.repository.UserRepositoryImpl

// ✅ 올바름
// Domain은 인터페이스만 정의, Data가 Domain을 import
interface UserRepository { ... }
```

## 📊 Clean vs Traditional Architecture

| 특징 | Traditional (Layered) | Clean Architecture |
|------|----------------------|-------------------|
| 비즈니스 로직 | Controller/Service에 섞임 | Use Case로 분리 |
| DB 변경 | 전체 코드 수정 | Repository만 수정 |
| 테스트 | DB 필요 | Mock으로 가능 |
| 재사용성 | 낮음 | 높음 (CLI, API 공유) |
| 학습 곡선 | 낮음 | 높음 |
| 초기 개발 속도 | 빠름 | 느림 |
| 장기 유지보수 | 어려움 | 쉬움 |

## 🤔 언제 사용해야 하나?

### Clean Architecture 추천
- 장기 프로젝트 (1년 이상)
- 복잡한 비즈니스 로직
- 팀 규모가 큼 (5명 이상)
- 요구사항 변경이 잦음
- 여러 클라이언트 (Web, Mobile, API)

### 간단한 아키텍처 추천
- 프로토타입, MVP
- 간단한 CRUD
- 1-2명 개발
- 짧은 프로젝트 (3개월 이하)

## 🎯 Kotlin/Spring의 이점

### Kotlin 언어 특성
- **Null Safety**: `User?` vs `User` - NPE 방지
- **Data Class**: 간결한 엔티티 정의
- **Sealed Class**: 타입 안전한 에러 처리
- **Extension Functions**: 확장 함수로 깔끔한 코드

### Spring Boot 생태계
- **자동 DI**: `@Service`, `@Repository`로 자동 연결
- **검증**: Jakarta Validation으로 DTO 검증
- **트랜잭션**: `@Transactional` 선언적 트랜잭션
- **테스트**: `@SpringBootTest`, `@WebMvcTest`

## 📚 더 알아보기

### 추천 자료
- 📖 Clean Architecture (Robert C. Martin 저서)
- 🎥 [Kotlin Clean Architecture](https://www.youtube.com/results?search_query=kotlin+clean+architecture)
- 📝 [The Clean Architecture (원문)](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- 🔧 [Spring Boot Clean Architecture 예제](https://github.com/search?q=spring+boot+clean+architecture)

### 관련 개념
- SOLID 원칙
- Hexagonal Architecture (Ports & Adapters)
- Onion Architecture
- Domain-Driven Design (DDD)
