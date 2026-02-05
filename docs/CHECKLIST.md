# Clean Architecture 구현 체크리스트 (Kotlin/Spring)

## 📋 프로젝트 셋업

### 초기 설정
- [x] Spring Initializr로 프로젝트 생성 (Gradle Kotlin, Spring Boot 3.5.0)
- [x] `build.gradle.kts` 설정
- [x] 필수 패키지 설치
  - [x] spring-boot-starter-web
  - [x] spring-boot-starter-validation
  - [x] jackson-module-kotlin
  - [x] kotlin-reflect
- [x] 개발 패키지 설치
  - [x] spring-boot-devtools
  - [x] mockk (테스트용, 버전 1.13.9)
- [x] 폴더 구조 생성
  ```
  src/main/kotlin/com/example/cleanarchitecture/
  ├── domain/
  │   ├── entity/
  │   ├── repository/
  │   ├── usecase/
  │   │   └── dto/
  │   └── exception/
  ├── data/
  │   ├── repository/
  │   └── datasource/
  └── presentation/
      ├── controller/
      ├── dto/
      └── exception/
  ```

---

## 🏗️ Domain Layer (비즈니스 핵심)

### Entity
- [x] `User.kt` 엔티티 생성 (data class)
  - [x] id, name, email, createdAt, updatedAt 필드
  - [x] `init` 블록에서 유효성 검사
  - [x] 이메일 형식 검증 (Extension Function)
  - [x] 이름 길이 검증 (최소 2자)
  - [x] `companion object`에 `create()` 팩토리 메서드
  - [x] `updateName()`, `updateEmail()` 메서드
  - [x] 외부 의존성 없음 확인 (순수 Kotlin만)

### Repository 인터페이스
- [x] `UserRepository.kt` 인터페이스 생성
  - [x] `findById(id: String): User?`
  - [x] `findByEmail(email: String): User?`
  - [x] `findAll(): List<User>`
  - [x] `save(user: User): User`
  - [x] `update(user: User): User`
  - [x] `deleteById(id: String): Boolean`
  - [x] 구현체 없이 인터페이스만 정의
  - [x] Spring 어노테이션 없음 (순수 Kotlin)

### Custom Exceptions
- [x] `DomainExceptions.kt` 생성
  - [x] `UserNotFoundException` 클래스
  - [x] `EmailAlreadyExistsException` 클래스
  - [x] `RuntimeException` 상속

### Use Case DTO
- [x] `UserUseCaseDto.kt` 생성
  - [x] `CreateUserInput` data class
  - [x] `UpdateUserInput` data class

### Use Cases
- [x] `CreateUserUseCase.kt`
  - [x] 이메일 중복 검사 로직
  - [x] `User.create()`로 엔티티 생성
  - [x] Repository를 통해 저장
  - [x] `@Service` 어노테이션
  - [x] Constructor injection

- [x] `GetUserByIdUseCase.kt`
  - [x] ID로 사용자 조회
  - [x] 없으면 `UserNotFoundException` throw
  - [x] Elvis operator (`?:`) 활용
  - [x] `@Service` 어노테이션

- [x] `GetAllUsersUseCase.kt`
  - [x] 전체 사용자 목록 반환
  - [x] `@Service` 어노테이션

- [x] `UpdateUserUseCase.kt`
  - [x] 사용자 존재 확인
  - [x] 이메일 변경 시 중복 검사
  - [x] Entity의 update 메서드 사용
  - [x] `let` 활용하여 nullable 처리
  - [x] `@Service` 어노테이션

- [x] `DeleteUserUseCase.kt`
  - [x] 사용자 존재 확인
  - [x] Repository를 통해 삭제
  - [x] `@Service` 어노테이션

---

## 💾 Data Layer (데이터 접근)

### Data Source
- [x] `InMemoryDataSource.kt` 생성
  - [x] `ConcurrentHashMap<String, User>`로 데이터 저장
  - [x] `save(user)` 메서드
  - [x] `findById(id)` 메서드
  - [x] `findByEmail(email)` 메서드 (firstOrNull 활용)
  - [x] `findAll()` 메서드
  - [x] `update(user)` 메서드
  - [x] `deleteById(id)` 메서드
  - [x] `@Component` 어노테이션

### Repository 구현체
- [x] `UserRepositoryImpl.kt` 생성
  - [x] `UserRepository` 인터페이스 구현
  - [x] `InMemoryDataSource` 의존성 주입
  - [x] 모든 메서드를 DataSource로 위임
  - [x] `@Repository` 어노테이션
  - [x] Domain 객체(User)만 반환

---

## 🎨 Presentation Layer (API)

### Request/Response DTO
- [x] `UserDto.kt` 생성
  - [x] `CreateUserRequest` data class
    - [x] `@field:NotBlank` 어노테이션
    - [x] `@field:Size(min = 2)` 어노테이션
    - [x] `@field:Email` 어노테이션
  - [x] `UpdateUserRequest` data class
  - [x] `UserResponse` data class
    - [x] `companion object`에 `from(user)` 메서드
  - [x] `ErrorResponse` data class

### Controller
- [x] `UserController.kt` 생성
  - [x] 모든 Use Case 의존성 주입
  - [x] `@RestController` 어노테이션
  - [x] `@RequestMapping("/api/users")` 어노테이션
  - [x] `createUser()` 메서드
    - [x] `@PostMapping` 어노테이션
    - [x] `HttpStatus.CREATED` 반환
    - [x] `@Valid @RequestBody` 파라미터
    - [x] CreateUserUseCase 호출
  - [x] `getAllUsers()` 메서드
    - [x] `@GetMapping` 어노테이션
    - [x] `map { UserResponse.from(it) }` 활용
  - [x] `getUserById()` 메서드
    - [x] `@GetMapping("/{id}")`
    - [x] `@PathVariable` 파라미터
  - [x] `updateUser()` 메서드
    - [x] `@PutMapping("/{id}")`
    - [x] `@Valid @RequestBody` 파라미터
  - [x] `deleteUser()` 메서드
    - [x] `@DeleteMapping("/{id}")`
    - [x] `HttpStatus.NO_CONTENT` 반환

### Global Exception Handler
- [x] `GlobalExceptionHandler.kt` 생성
  - [x] `@RestControllerAdvice` 어노테이션
  - [x] `handleUserNotFoundException()` 메서드
    - [x] `@ExceptionHandler(UserNotFoundException::class)`
    - [x] 404 상태 코드 반환
  - [x] `handleEmailAlreadyExistsException()` 메서드
    - [x] `@ExceptionHandler(EmailAlreadyExistsException::class)`
    - [x] 409 상태 코드 반환
  - [x] `handleIllegalArgumentException()` 메서드
    - [x] `@ExceptionHandler(IllegalArgumentException::class)`
    - [x] 400 상태 코드 반환
  - [x] `handleValidationException()` 메서드
    - [x] `@ExceptionHandler(MethodArgumentNotValidException::class)`
    - [x] 필드 에러 메시지 조합
    - [x] 400 상태 코드 반환
  - [x] `handleGenericException()` 메서드
    - [x] 500 상태 코드 반환

---

## 🚀 Application 설정

### application.yml
- [x] `src/main/resources/application.yml` 생성
  - [x] `spring.application.name` 설정 (clean-architecture-api)
  - [x] `server.port` 설정 (8080)
  - [x] `logging.level` 설정 (DEBUG for cleanarchitecture, INFO for spring.web)

### Main Application
- [x] `CleanArchitectureApplication.kt` 생성
  - [x] `@SpringBootApplication` 어노테이션
  - [x] `main()` 함수에서 `runApplication<>()` 호출

---

## ✅ 테스트 및 검증

### 기능 테스트
- [x] 서버 실행 (`./gradlew bootRun`) — Java 17 설정 필요 (`JAVA_HOME`)
- [x] POST /api/users - 사용자 생성
  - [x] 정상 케이스 (201)
  - [x] 이메일 중복 (409)
  - [x] 잘못된 이메일 형식 (400)
  - [x] 짧은 이름 (400)
- [x] GET /api/users - 전체 조회
  - [x] 빈 배열 반환
  - [x] 여러 사용자 반환
- [x] GET /api/users/:id - 상세 조회
  - [x] 정상 케이스 (200)
  - [x] 존재하지 않는 ID (404)
- [x] PUT /api/users/:id - 수정
  - [x] 이름만 수정
  - [x] 이메일만 수정
  - [x] 둘 다 수정
  - [x] 중복 이메일로 수정 시도 (409)
  - [x] 존재하지 않는 ID (404)
- [x] DELETE /api/users/:id - 삭제
  - [x] 정상 케이스 (204)
  - [x] 존재하지 않는 ID (404)

### 아키텍처 검증
- [x] Domain Layer 확인
  - [x] Spring Framework import 없음 (UserRepository 인터페이스)
  - [x] 순수 비즈니스 로직만 포함
  - [x] 인터페이스만 정의 (구현 X)
- [x] Data Layer 확인
  - [x] `UserRepository` 인터페이스 구현
  - [x] Domain 객체 반환
  - [x] Domain Layer import
  - [x] `@Repository` 어노테이션
- [x] Presentation Layer 확인
  - [x] Use Case만 호출
  - [x] Repository 직접 호출 안함
  - [x] HTTP 관심사만 처리
  - [x] `@RestController` 어노테이션
- [x] DI 확인
  - [x] Spring이 자동으로 Bean 등록
  - [x] Constructor Injection 사용

### 코드 품질
- [x] Gradle 빌드 성공 (`./gradlew build`)
- [x] Kotlin null safety 활용 (`User?` vs `User`)
- [x] 모든 public 메서드에 타입 정의
- [x] Data class 적절히 사용
- [x] Extension function 활용

---

## 🎓 학습 목표 달성 확인

### 개념 이해
- [ ] Clean Architecture의 의존성 규칙을 설명할 수 있다
- [ ] 왜 레이어를 분리하는지 설명할 수 있다
- [ ] Repository 패턴의 장점을 설명할 수 있다
- [ ] Use Case 패턴의 목적을 설명할 수 있다
- [ ] 의존성 역전 원칙(DIP)을 설명할 수 있다

### Kotlin 활용
- [ ] Data class의 장점을 이해한다
- [ ] Null safety (`User?`)를 활용할 수 있다
- [ ] Elvis operator (`?:`)를 사용할 수 있다
- [ ] Let, Also, Apply를 적절히 사용할 수 있다
- [ ] Companion object로 팩토리 메서드를 만들 수 있다
- [ ] Extension function을 활용할 수 있다

### Spring 활용
- [ ] `@Service`, `@Repository` 어노테이션의 역할을 안다
- [ ] Constructor Injection을 이해한다
- [ ] `@RestController`와 `@RequestMapping`을 사용할 수 있다
- [ ] Jakarta Validation을 활용할 수 있다
- [ ] `@RestControllerAdvice`로 전역 예외 처리를 할 수 있다

### 실전 적용
- [ ] 새로운 엔티티를 추가할 수 있다
- [ ] 새로운 Use Case를 추가할 수 있다
- [ ] In-Memory → Spring Data JPA로 교체할 수 있다
- [ ] REST API → GraphQL로 전환할 수 있다
- [ ] Mock Repository로 테스트할 수 있다

---

## 🚀 추가 도전 과제 (선택)

### 고급 기능
- [ ] Jakarta Validation 커스텀 어노테이션
- [x] JUnit 5 + MockK로 단위 테스트 작성
  - [x] Entity 테스트 (UserTest.kt - 10 tests)
  - [x] Use Case 테스트 (Given-When-Then) - 5개 UseCase 전체 (10 tests)
  - [x] Repository 테스트 (UserRepositoryImplTest.kt - 10 tests)
- [ ] SpringDoc OpenAPI로 API 문서화
  - [ ] `@Operation`, `@ApiResponse` 어노테이션
  - [ ] Swagger UI 확인
- [ ] Spring Data JPA Data Source 구현
  - [ ] `@Entity` 클래스 생성
  - [ ] JpaRepository 인터페이스
  - [ ] Entity ↔ Domain 변환
- [ ] Sealed class로 Result 타입 구현
  - [ ] Success, Failure 처리
- [ ] 로깅 시스템 추가 (Logback)
- [ ] Docker 컨테이너화
  - [ ] Dockerfile
  - [ ] docker-compose.yml

### 아키텍처 개선
- [ ] Mapper 패턴 적용
  - [ ] Request → Input 매핑
  - [ ] Domain → Response 매핑
- [ ] 페이지네이션 구현
  - [ ] `Pageable` 활용
  - [ ] `Page<UserResponse>` 반환
- [ ] 정렬, 필터링 기능
- [ ] Soft delete 구현
  - [ ] `deletedAt` 필드 추가
- [ ] Audit 필드 추가
  - [ ] createdBy, updatedBy
  - [ ] `@CreatedBy`, `@LastModifiedBy`

### Kotlin 고급 기능
- [ ] Scope functions 활용 (let, also, apply, run)
- [ ] Sealed class로 에러 계층 구조
- [ ] Extension functions로 유틸리티
- [ ] Type-safe builders (DSL)
- [ ] Coroutines 비동기 처리 (선택)

---

## 📊 완료율

### 필수 항목 완료율
- 프로젝트 셋업: 7 / 7 ✅
- Domain Layer: 30 / 30 ✅
- Data Layer: 8 / 8 ✅
- Presentation Layer: 12 / 12 ✅
- Application: 4 / 4 ✅
- 테스트: 20 / 20 ✅

**총 진행률**: 81 / 101 (80%)

### 선택 항목 완료율
- 추가 도전 과제: 4 / 16

---

## 💡 다음 단계

### 이 과제를 완료했다면
- [ ] Day 2: Database 인덱싱 및 쿼리 최적화로 이동
- [ ] GitHub에 코드 업로드
- [ ] 배운 내용 정리 (블로그, 노션)
- [ ] 팀원에게 Clean Architecture 설명

### 더 깊이 공부하려면
- [ ] 📖 "Clean Architecture" 책 읽기
- [ ] 🎥 Kotlin Clean Architecture 강의 시청
- [ ] 💻 오픈소스 프로젝트에서 Clean Architecture 적용 사례 분석
- [ ] 🏗️ 실제 프로젝트에 적용해보기
- [ ] 🔧 Spring Boot + Kotlin 공식 문서 읽기

---

## 🎯 핵심 체크포인트

### ✅ 반드시 확인할 것
1. **Domain Layer가 순수한가?**
   - `UserRepository` 인터페이스에 Spring 어노테이션 없음
   - `User` 엔티티에 외부 의존성 없음
   - Use Case만 `@Service` 사용

2. **의존성 방향이 올바른가?**
   ```
   Presentation → Domain ← Data
        ↓            ↑
     Spring      순수 Kotlin
   ```

3. **Kotlin 특성을 활용했는가?**
   - Data class
   - Null safety (`User?`)
   - Elvis operator (`?:`)
   - Let, also, apply
   - Companion object
   - Extension function

4. **Spring DI가 자동으로 동작하는가?**
   - `@Service`, `@Repository`, `@Component` 확인
   - Constructor Injection 사용
   - 별도 설정 파일 불필요

5. **테스트 가능한 구조인가?**
   - Use Case를 Mock Repository로 테스트 가능
   - 각 레이어가 독립적으로 테스트 가능

---

## 🔗 관련 문서
- [README.md](../README.md) - 과제 개요
- [ARCHITECTURE.md](./ARCHITECTURE.md) - Clean Architecture 이론
- [GUIDE.md](./GUIDE.md) - 단계별 구현 가이드
- [EXAMPLES.md](./EXAMPLES.md) - 빠른 코드 참조

화이팅! 🚀
