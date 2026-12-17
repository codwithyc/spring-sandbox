# DependencyInversionPrinciple

## 0. 문서 메타
- 문서명: DIP — 의존관계 역전 원칙
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**DIP(Dependency Inversion Principle, 의존관계 역전 원칙)** 는 SOLID 의 D 로, 다음 두 문장으로 정의됩니다.

1. 상위 모듈은 하위 모듈에 의존해서는 안 된다. **둘 다 추상화에 의존**해야 한다.
2. 추상화는 세부 사항에 의존해서는 안 된다. **세부 사항이 추상화에 의존**해야 한다.

- **상위 모듈**: 업무 규칙을 담은 쪽 (`MemberService`)
- **하위 모듈**: 기술 세부 구현 (`MemoryMemberRepository`, `JdbcMemberRepository`)
- **추상화**: 둘 사이의 약속 (`MemberRepository` 인터페이스)

> 한 줄 요약: **구현이 아니라 인터페이스에 의존하라.**

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
업무 규칙(서비스)이 기술 구현(저장소)에 직접 의존하면, 기술을 바꿀 때마다 업무 규칙 코드가 흔들립니다.
더 중요한 쪽(업무 규칙)이 덜 중요한 쪽(저장 방식)의 변화에 끌려다니는 구조입니다.

### 도입 이유
- 업무 규칙은 «저장한다»는 약속만 알고, 저장 방식이 메모리인지 DB 인지 모릅니다.
- 저장 방식이 바뀌어도 업무 규칙 코드는 그대로입니다.

### 미도입 시 리스크
- 기술 교체(DB 변경, 외부 API 변경)가 업무 코드 수정으로 번집니다.

## 3. 내부 동작 (How it works) — 무엇이 «역전»되는가

```text
DIP 적용 전                    DIP 적용 후
MemberService                 MemberService ──→ MemberRepository (인터페이스)
     │                                                ▲
     ▼                                                │ implements
MemoryMemberRepository        MemoryMemberRepository ─┘
```

- 적용 전: 화살표(의존 방향)가 상위 → 하위 구현으로 바로 향합니다.
- 적용 후: 하위 구현이 인터페이스를 향해 화살표를 그립니다. **하위 구현이 상위가 정한 약속을 따르는 쪽**이 됩니다.
- 인터페이스는 상위 모듈이 «나는 이런 기능이 필요하다»고 정의한 것입니다. 그래서 의존의 주도권이 하위에서 상위로 **역전**됩니다.

## 4. 핵심 구성요소/옵션

| 요소 | 역할 |
|---|---|
| 추상화(인터페이스) | 상위 모듈이 필요한 기능을 약속으로 정의 |
| 구현 클래스 | 약속을 실제로 채움 |
| 조립자 | 어떤 구현을 넣을지 정해서 연결. Spring 에서는 **컨테이너** |

## 5. 프로젝트 사용 구간
- 서비스는 저장소·외부 연동을 인터페이스 타입으로 받습니다.
- **DIP 만으로는 부족합니다.** 필드 타입을 인터페이스로 바꿔도, 클래스 안에서 `new MemoryMemberRepository()` 를 하면 여전히 구현에 의존합니다. «누가 구현을 골라서 넣어 주는가»를 해결하는 것이 DI 와 컨테이너입니다. → `spring/core/DependencyInjection.md`

## 6. 프로젝트 정책 (필수)
- 상위 계층(`application`)은 하위 기술 구현(`infrastructure`)을 직접 참조하지 않고, 인터페이스를 통해 의존합니다(`FOLDERING_POLICY.md` 의존 방향 규칙과 같은 방향).

## 7. 예시 코드

```java
// DIP 위반: 인터페이스 타입이지만 구현을 직접 new → 여전히 구현에 의존
public class MemberService {
    private final MemberRepository repo = new MemoryMemberRepository();
}

// DIP 준수: 인터페이스만 알고, 구현은 바깥에서 받음
public class MemberService {
    private final MemberRepository repo;
    public MemberService(MemberRepository repo) { this.repo = repo; }
}
```

## 8. 예외/주의사항/보안
- DIP 는 «Dependency Injection(의존성 주입)»과 이름이 비슷하지만 다른 개념입니다. DIP 는 **설계 원칙**, DI 는 그 원칙을 실현하는 **방법**입니다.
- 모든 클래스에 인터페이스를 만들라는 뜻은 아닙니다. 경계(교체 가능성이 있는 곳)에 적용합니다.

## 9. 테스트 포인트
- [ ] 서비스 클래스가 구현 클래스 이름을 전혀 참조하지 않는다 (필드·생성자 타입이 인터페이스)
- [ ] 서비스 코드를 바꾸지 않고 다른 구현을 넣어도 동작한다

## 10. 트레이드오프/대안
- 추상화 계층이 늘어나는 비용이 있습니다. 바뀔 가능성이 낮은 곳까지 적용하면 오히려 읽기 어려워집니다.

## 11. 참고자료
- Robert C. Martin — The Dependency Inversion Principle (1996)
- Spring Framework Reference — Dependency Injection  
  https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
