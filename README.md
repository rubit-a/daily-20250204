# Day 1: Clean Architecture 기반 REST API 설계

## 📅 과제 정보
- **날짜**: 2025년 2월 4일
- **난이도**: ⭐⭐⭐ (중급)
- **예상 소요 시간**: 4-6시간
- **키워드**: `Clean Architecture`, `의존성 역전`, `레이어 분리`, `DI 패턴`

## 🎯 학습 목표

### 핵심 목표
1. **Clean Architecture의 핵심 개념 이해**
   - 의존성 규칙 (Dependency Rule)
   - 레이어 간 책임 분리
   - 의존성 역전 원칙 (DIP)

2. **실전 아키텍처 패턴 적용**
   - Repository 패턴
   - Use Case 패턴
   - Dependency Injection

3. **테스트 가능한 코드 작성**
   - 각 레이어별 독립적인 테스트
   - Mock 객체를 활용한 단위 테스트

### 부가 목표
- Kotlin의 고급 언어 기능 활용 (data class, sealed class 등)
- SOLID 원칙의 실전 적용
- 확장 가능한 API 구조 설계

## 🛠️ 기술 스택

### 필수
- **Language**: Kotlin 1.9+
- **Framework**: Spring Boot 3.x
- **Build Tool**: Gradle (Kotlin DSL)
- **DI Container**: Spring DI (내장)

### 선택 (추천)
- **Validation**: Jakarta Validation (Bean Validation)
- **Database**: 초기에는 In-Memory, 이후 Spring Data JPA + PostgreSQL
- **Testing**: JUnit 5 + MockK
- **API 문서화**: SpringDoc OpenAPI (Swagger)

## 📋 과제 요구사항

### 기능 요구사항
사용자(User) 관리 REST API 구현:

1. **사용자 생성** - `POST /api/users`
   - 이름, 이메일 필수
   - 이메일 중복 검증
   - 유효성 검사

2. **사용자 목록 조회** - `GET /api/users`
   - 전체 사용자 목록 반환
   - (선택) 페이지네이션

3. **사용자 상세 조회** - `GET /api/users/:id`
   - ID로 특정 사용자 조회
   - 존재하지 않을 경우 404 에러

4. **사용자 정보 수정** - `PUT /api/users/:id`
   - 이름, 이메일 수정 가능
   - 수정 시 유효성 검사

5. **사용자 삭제** - `DELETE /api/users/:id`
   - Soft delete 또는 Hard delete

### 아키텍처 요구사항

#### 1. 레이어 구조
```
src/main/kotlin/com/example/cleanarchitecture/
├── domain/              # 비즈니스 로직 (외부 의존성 없음)
│   ├── entity/         # User 엔티티
│   ├── repository/     # UserRepository 인터페이스
│   └── usecase/        # CreateUser, GetUser 등
├── data/               # 데이터 접근
│   ├── repository/     # UserRepository 구현체
│   └── datasource/     # InMemoryDataSource
└── presentation/       # API 레이어
    ├── controller/     # UserController (Spring @RestController)
    ├── dto/            # Request/Response DTO
    └── exception/      # 전역 예외 핸들러
```

#### 2. 의존성 규칙
- Domain 레이어는 다른 레이어에 의존하지 않음
- Data 레이어는 Domain 레이어만 의존
- Presentation 레이어는 Domain 레이어만 의존
- 모든 의존성은 인터페이스를 통해 주입

#### 3. 핵심 패턴
- **Repository Pattern**: 데이터 접근 추상화
- **Use Case Pattern**: 비즈니스 로직 캡슐화
- **Dependency Injection**: 느슨한 결합

## 📚 참고 문서
- [ARCHITECTURE.md](./docs/ARCHITECTURE.md) - Clean Architecture 이론
- [GUIDE.md](./docs/GUIDE.md) - 단계별 구현 가이드
- [CHECKLIST.md](./docs/CHECKLIST.md) - 구현 체크리스트
- [EXAMPLES.md](./docs/EXAMPLES.md) - 코드 예제

## ✅ 완료 기준

### 필수
- [ ] 모든 API 엔드포인트가 정상 동작
- [ ] Clean Architecture 레이어 구조 준수
- [ ] Spring DI를 통한 의존성 주입
- [ ] 각 레이어의 책임이 명확히 분리됨
- [ ] Kotlin의 타입 안정성 활용 (nullable 타입 적절히 사용)

### 선택
- [ ] 단위 테스트 작성 (JUnit 5 + MockK, 커버리지 70% 이상)
- [ ] API 문서화 (SpringDoc OpenAPI)
- [ ] 전역 예외 핸들러 및 로깅
- [ ] Docker 컨테이너화

## 🚀 다음 단계 (Day 2 연계)
이번 과제에서 구축한 Clean Architecture 구조를 기반으로:
- Day 2에서 Database 쿼리 최적화 적용
- Day 3에서 Redis 캐싱 레이어 추가
- Day 6에서 JWT 인증 시스템 통합

## 💡 학습 포인트

### 이번 과제에서 배울 것
1. **왜 레이어를 분리하는가?**
   - 테스트 용이성
   - 유지보수성
   - 비즈니스 로직의 독립성

2. **의존성 역전이 왜 중요한가?**
   - 프레임워크에 종속되지 않는 코드
   - 데이터베이스 변경이 쉬운 구조
   - Mock 테스트 가능

3. **실무에서 어떻게 활용하는가?**
   - 마이크로서비스 아키텍처 설계
   - 레거시 시스템 리팩토링
   - 팀 협업 시 명확한 책임 분리

## 📞 도움이 필요할 때
- Clean Architecture 개념이 어렵다면 → [ARCHITECTURE.md](./docs/ARCHITECTURE.md) 참고
- 구현 순서가 궁금하다면 → [GUIDE.md](./docs/GUIDE.md) 참고
- 막히는 부분이 있다면 → [EXAMPLES.md](./docs/EXAMPLES.md)의 예제 코드 참고
