package com.example.cleanarchitecture.domain.usecase

import com.example.cleanarchitecture.domain.entity.User
import com.example.cleanarchitecture.domain.exception.EmailAlreadyExistsException
import com.example.cleanarchitecture.domain.repository.UserRepository
import com.example.cleanarchitecture.domain.usecase.dto.CreateUserInput
import io.mockk.every    // mock 객체의 메서드 호출 시 반환값을 정의 (stubbing)
import io.mockk.mockk    // 가짜(mock) 객체를 생성하는 함수
import io.mockk.slot     // 메서드에 전달된 인자를 캡처하여 저장하는 슬롯
import io.mockk.verify   // mock 객체의 메서드 호출 기록을 사후 검증하는 함수
                         // verify는 메서드를 호출하는 것이 아니라,
                         // 이미 실행된 코드(When 단계)에서 mock의 메서드가
                         // 몇 번, 어떤 인자로 호출되었는지 기록을 되돌아보며 확인한다
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CreateUserUseCaseTest {

    // mockk<T>() : T 타입의 가짜 객체를 생성한다
    // 실제 DB 연결 없이 UserRepository의 동작을 시뮬레이션할 수 있다
    // UseCase는 이 mock 객체를 진짜 Repository라고 인식하고 동작한다
    private val userRepository: UserRepository = mockk()
    private val createUserUseCase = CreateUserUseCase(userRepository)

    @Test
    fun `execute should create user when email is unique`() {
        // Given
        val input = CreateUserInput("홍길동", "hong@example.com")

        // slot<T>() : 메서드 호출 시 전달되는 인자를 캡처하기 위한 슬롯
        // save()에 어떤 User 객체가 전달되는지 잡아두기 위해 사용
        val userSlot = slot<User>()

        // every { ... } returns 값 : mock 메서드가 호출되면 지정한 값을 반환하도록 설정
        // "findByEmail이 호출되면 null을 반환해라" → 중복 이메일이 없는 상황을 시뮬레이션
        every { userRepository.findByEmail("hong@example.com") } returns null

        // every { ... } answers { ... } : 반환값을 동적으로 결정할 때 사용
        // capture(userSlot) : save()에 전달된 User 인자를 userSlot에 저장
        // userSlot.captured : 캡처된 값을 그대로 반환 (save가 저장한 객체를 돌려주는 동작)
        every { userRepository.save(capture(userSlot)) } answers { userSlot.captured }

        // When
        val result = createUserUseCase.execute(input)

        // Then
        assertNotNull(result)
        assertEquals("홍길동", result.name)
        assertEquals("hong@example.com", result.email)
        assertNotNull(result.id)

        // verify는 메서드를 호출하는 것이 아니다
        // MockK가 mock 객체의 모든 호출 기록을 내부에 저장해두고 있다가,
        // verify 시점에 그 기록을 조회하여 기대한 대로 호출되었는지 확인하는 것이다
        //
        // 흐름 정리:
        //   every  → "이렇게 호출되면 이 값을 반환해라" (사전 설정, Given)
        //   execute() → 실제 비즈니스 로직 실행, 이 과정에서 mock 메서드가 호출됨 (When)
        //   verify → 실행 기록을 뒤돌아보며 "이 메서드가 N번 호출되었는가?" 검증 (Then)
        //
        // exactly = 1 : 정확히 1번 호출되었는지 확인
        verify(exactly = 1) { userRepository.findByEmail("hong@example.com") }

        // any() : 어떤 인자든 상관없이 매칭 (인자 값에 관계없이 호출 여부만 확인)
        verify(exactly = 1) { userRepository.save(any()) }
    }

    @Test
    fun `execute should throw EmailAlreadyExistsException when email is duplicate`() {
        // Given
        val input = CreateUserInput("홍길동", "hong@example.com")
        val existingUser = User.create("기존사용자", "hong@example.com")

        // 이미 존재하는 사용자를 반환 → 이메일 중복 상황 시뮬레이션
        every { userRepository.findByEmail("hong@example.com") } returns existingUser

        // When & Then
        assertThrows<EmailAlreadyExistsException> {
            createUserUseCase.execute(input)
        }

        // execute() 실행 중에 findByEmail이 1번 호출되었는지 기록을 확인
        verify(exactly = 1) { userRepository.findByEmail("hong@example.com") }
        // execute() 실행 중에 save가 한 번도 호출되지 않았는지 기록을 확인
        // 이메일이 중복이면 예외가 발생하여 save()까지 도달하지 않아야 한다
        verify(exactly = 0) { userRepository.save(any()) }
    }
}
