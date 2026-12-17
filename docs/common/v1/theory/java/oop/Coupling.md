# Coupling

## 0. 문서 메타
- 문서명: 결합도(Coupling)와 의존성(Dependency)
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**의존성(Dependency)** 은 어떤 객체가 일하는 데 꼭 필요한 다른 객체입니다.
`MemberService` 가 회원을 저장하려면 `MemberRepository` 가 있어야 하므로, `MemberRepository` 는 `MemberService` 의 의존성입니다.

**결합도(Coupling)** 는 한 클래스가 다른 클래스에 **얼마나 강하게 묶여 있는지**의 정도입니다.
판단 기준은 하나입니다.

> **«저쪽 구현을 교체하면, 이 파일도 고쳐야 하나?»** → 그렇다면 결합도가 높다.

- **강한 결합(Tight Coupling)**: 구현 클래스를 직접 알고, 직접 만든다. 교체하면 함께 고쳐야 한다.
- **느슨한 결합(Loose Coupling)**: 인터페이스만 알고, 바깥에서 받는다. 교체해도 그대로다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
결합도가 높으면 한 곳의 변경이 여러 곳으로 퍼집니다.
`MemoryMemberRepository` 를 `JdbcMemberRepository` 로 **교체**하려 할 때, 구현 클래스 이름을 직접 쓴 모든 클래스를 찾아 고쳐야 합니다.

### 도입 이유 (결합도를 낮추면)
- **교체가 국소화됩니다**: 바뀌는 건 «무엇을 꽂을지 정하는 곳» 한 군데뿐입니다.
- **테스트가 쉬워집니다**: 가짜 구현을 넣어 대상 클래스만 검증할 수 있습니다.
- **이해가 쉬워집니다**: 클래스가 자기 역할에만 집중합니다.

### 미도입 시 리스크
- 작은 변경에도 수정 범위가 커지고, 빠뜨린 곳에서 버그가 납니다.
- 테스트할 때 진짜 DB·외부 서버가 필요해집니다.

## 3. 내부 동작 (How it works) — 구분하는 법

### 결합도가 높다는 신호

| 신호 | 예시 | 왜 문제인가 |
|---|---|---|
| 클래스 안에서 협력 객체를 직접 `new` | `new MemoryMemberRepository()` | 어떤 구현을 쓸지 이 클래스가 정해 버림 |
| 필드·파라미터 타입이 구현 클래스 | `private MemoryMemberRepository repo;` | 인터페이스가 아니라 구체 클래스에 묶임 |
| `static` 이나 `getInstance()` 로 직접 꺼내 씀 | `DbUtil.connect()`, `Repo.getInstance()` | 바꿔 끼울 틈이 없음 |
| 테스트하려면 진짜 DB·외부 서버가 필요 | 가짜로 바꿀 방법이 없음 | 위 세 가지의 결과 |

### «수정»과 «교체»는 다릅니다
- `MemoryMemberRepository` 의 **내부 구현을 수정**하는 것은(메서드 이름·파라미터가 그대로라면) 사용하는 쪽에 영향이 없습니다.
- 결합도 문제는 **다른 구현으로 교체**할 때 드러납니다.
- 인터페이스의 **메서드 시그니처 자체를 바꾸면** 느슨한 결합이어도 사용하는 쪽을 고쳐야 합니다. 약속이 바뀐 것이므로 DI 로 막을 수 있는 문제가 아닙니다.

### 결합도를 낮추는 방법
1. **인터페이스에 의존합니다** → `Interface.md`, `DependencyInversionPrinciple.md`
2. **바깥에서 받습니다**(생성자 주입) → `spring/core/DependencyInjection.md`
3. 그러면 «누군가는 바깥에서 만들어 넣어야» 합니다. 이 조립을 Spring 컨테이너가 대신합니다. → `spring/core/IocContainer.md`

## 4. 핵심 구성요소/옵션

| 용어 | 의미 |
|---|---|
| 의존성 | 일하는 데 필요한 다른 객체 |
| 결합도 | 다른 클래스에 묶인 정도. 낮을수록 좋음 |
| 응집도(Cohesion) | 한 클래스 안의 요소들이 한 가지 역할로 모여 있는 정도. 높을수록 좋음 |
| 의존관계 주입(DI) | 의존성을 바깥에서 넣어 주는 방식 |

«결합도는 낮게, 응집도는 높게»가 함께 쓰이는 설계 기준입니다.

## 5. 프로젝트 사용 구간
- `common` 의 `ApiEnvelopes` 는 `Clock` 을 직접 만들지 않고 생성자로 받습니다(`TimeConfig` 가 빈으로 제공). 그래서 테스트에서 고정된 시계를 넣을 수 있습니다.

## 6. 프로젝트 정책 (필수)
- 협력 객체는 클래스 안에서 `new` 하지 않고 생성자로 받습니다.
- 협력 객체의 타입은 가능하면 인터페이스로 둡니다.
- 새 코드 리뷰 시 위 «신호» 표로 점검합니다.

## 7. 예시 코드

```java
// 강한 결합: 구현 이름을 알고, 직접 만든다
public class MemberService {
    private final MemoryMemberRepository repo = new MemoryMemberRepository();
}

// 느슨한 결합: 인터페이스만 알고, 받는다
public class MemberService {
    private final MemberRepository repo;
    public MemberService(MemberRepository repo) { this.repo = repo; }
}
```

## 8. 예외/주의사항/보안
- 결합도를 «0» 으로 만들 수는 없습니다. 의존성 자체가 없어지는 게 아니라, **구현이 아닌 약속(인터페이스)에 의존**하도록 바꾸는 것입니다.
- 바뀔 일 없는 값 객체(`List`, DTO)까지 인터페이스로 감쌀 필요는 없습니다.

## 9. 테스트 포인트
- [ ] 강한 결합 클래스는 생성자 파라미터가 없고 필드 타입이 구현 클래스다 → 교체 입구가 없다
- [ ] 느슨한 결합 클래스는 생성자로 가짜 구현을 넣어 단위 테스트할 수 있다
- [ ] 설정만 바꿔 구현을 교체해도 사용하는 클래스는 수정되지 않는다

## 10. 트레이드오프/대안
- 느슨한 결합은 파일과 추상화가 늘어나고, 실제로 무엇이 실행되는지 찾는 데 한 단계가 더 듭니다.
- 교체 가능성이 실제로 있는 경계(저장소, 외부 연동, 시간·난수 같은 환경 의존)부터 적용합니다.

## 11. 참고자료
- Martin Fowler — Inversion of Control Containers and the Dependency Injection pattern  
  https://martinfowler.com/articles/injection.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
