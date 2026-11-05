# SpringCore

## 0. 문서 메타
- 문서명: Spring Core — 정의와 필요성 (개요)
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

이 문서는 Spring Core 의 **정의 · 필요성 · 의의**를 정리하고, 세부 개념 문서로 연결하는 개요입니다.

| 순서 | 개념 | 문서 |
|---|---|---|
| 1 | 클래스와 객체 | `java/oop/ClassAndObject.md` |
| 2 | `new` 연산자 | `java/oop/NewOperator.md` |
| 3 | 인터페이스 | `java/oop/Interface.md` |
| 4 | 결합도와 의존성 | `java/oop/Coupling.md` |
| 5 | DIP · OCP | `java/oop/DependencyInversionPrinciple.md` · `java/oop/OpenClosedPrinciple.md` |
| 6 | IoC (제어의 역전) | `spring/core/InversionOfControl.md` |
| 7 | DI (의존성 주입) | `spring/core/DependencyInjection.md` |
| 8 | IoC 컨테이너 | `spring/core/IocContainer.md` |
| 9 | 빈 | `spring/core/Bean.md` |

## 1. 정의 (What)

Spring Core 는 **IoC 컨테이너를 중심으로 한 스프링 프레임워크의 기반 기능 묶음**입니다.
컨테이너가 설정 정보(`@Component`, `@Bean`)를 보고 객체(빈)를 **생성**하고, 객체 간 의존관계를 **주입(DI)** 하고, **생명주기를 관리**합니다.

자바에서 객체의 기능을 쓰려면 먼저 `new` 로 클래스(설계도)에서 객체(실물)를 **생성**하고, 그 객체가 일하는 데 필요한 다른 객체(의존성)를 **연결**한 뒤에야 메서드를 **호출**할 수 있습니다.
Spring 없이는 생성과 연결을 개발자가 직접 하지만, Spring Core 를 쓰면 **컨테이너가 생성과 연결을 대신**하고, 개발자는 메서드를 호출하는 비즈니스 로직에 집중합니다.

| 단계 | 코드 | Spring 없이 | Spring Core |
|---|---|---|---|
| ① 생성 | `new MemberService(...)` | 개발자 | **컨테이너** |
| ② 연결 | `repo` 를 `service` 에 넘김 | 개발자 | **컨테이너 (DI)** |
| ③ 호출 | `service.join(member)` | 개발자 | 개발자 |

- «기능 묶음»은 Docker 같은 도구가 아니라 **라이브러리 모듈의 묶음**을 뜻합니다: `spring-core`(공통 유틸), `spring-beans`(빈 정의·`BeanFactory`), `spring-context`(`ApplicationContext`), `spring-expression`(SpEL). 공식 문서의 *Core Technologies* 장이 이 범위입니다.
- 이 묶음이 제공하는 «관리자»가 IoC 컨테이너이고, 컨테이너가 관리하는 객체가 빈입니다.

> 한 줄 요약: 객체의 **생성과 연결은 컨테이너가**, 객체의 **사용은 개발자 코드가** 맡습니다.

## 2. 왜 필요한가 (Why)

Spring Core 는 객체를 **«생성·조립하는 책임»과 «사용하는 책임»을 분리**하기 위해 필요합니다.

### 해결하려는 문제
사용하는 쪽이 의존성을 직접 `new` 하면 강한 결합이 됩니다. → `java/oop/Coupling.md`

```java
public class MemberService {
    private final MemoryMemberRepository repo = new MemoryMemberRepository();
}
```

- **교체가 퍼진다**: 다른 구현으로 교체하면 구현 이름을 직접 쓴 모든 클래스를 고쳐야 합니다.
- **테스트가 어렵다**: 내부에서 고정돼 가짜로 바꿀 수 없습니다.
- **관리가 흩어진다**: 생성·개수·정리 시점이 코드 곳곳에 퍼집니다.

세 문제의 원인은 하나입니다. **객체를 쓰는 코드가 객체를 만드는 일까지 떠안고 있다**는 점입니다.

### 도입 이유
결합도를 낮추는 것은 **인터페이스에 의존 + 생성자로 주입받는 설계**입니다(DIP · OCP).
그러면 누군가는 바깥에서 객체를 만들어 넣어야 하고, 클래스가 많아지면 그 조립 코드를 사람이 관리하기 어렵습니다.
Spring Core 는 그 **조립 코드를 대신 실행**합니다.

정확히는 Spring Core 가 결합도를 낮추는 것이 아니라, **결합도를 낮춘 구조를 현실적으로 유지할 수 있게** 해 줍니다.

### 정리
> Spring Core 를 쓰는 이유는 객체의 생성과 의존관계 연결을 컨테이너에 맡겨서, 인터페이스와 DI 로 **결합도를 낮춘 구조를 쉽게 유지**하고, 객체의 **생성 · 연결 · 생명주기를 한곳에서 효율적으로 관리**하기 위해서입니다.

## 3. 내부 동작 (How it works)
컨테이너는 시작할 때 찾기 → 순서 정하기 → 생성 → 주입 → 보관(싱글톤) 순서로 동작합니다. → `IocContainer.md` 3장

## 4. 핵심 구성요소/옵션
| 용어 | 한 줄 정의 |
|---|---|
| IoC | 생성·연결의 주도권이 개발자 코드에서 컨테이너로 넘어가는 것 |
| DI | 의존성을 바깥에서 넣어 주는 방식 |
| IoC 컨테이너 | 빈을 생성·보관·주입·생명주기 관리하는 객체 (`ApplicationContext`) |
| 빈 | 컨테이너가 관리하는 객체 |

## 5. 프로젝트 사용 구간
- 운영 코드의 `common` 컴포넌트(`ApiEnvelopes`, `RequestIdFilter`, `GlobalExceptionHandler`, `Clock`)는 모두 컨테이너가 관리하는 빈입니다.
- 앞으로 다룰 스프링 기능도 모두 이 위에서 동작합니다.
  - 웹: `@Controller` 도 빈이라 컨테이너가 만들고 요청을 연결합니다.
  - 트랜잭션: `@Transactional` 은 컨테이너가 빈을 만들 때 프록시로 감싸서 동작합니다.
  - 데이터: JPA Repository 구현체도 컨테이너가 만들어 주입합니다.
  - 보안: 보안 필터도 빈으로 등록됩니다.

## 6. 프로젝트 정책 (필수)
- 협력 객체는 생성자 주입으로 받고, 타입은 가능하면 인터페이스로 둡니다. → `DependencyInjection.md` 6장

## 7. 예시 코드
- 강한 결합 vs 생성자 주입: `java/oop/Coupling.md` 7장
- 설정 클래스로 조립: `IocContainer.md` 7장

## 8. 예외/주의사항/보안
- 컨테이너는 표시(`@Bean`, `@Component`)한 클래스만 관리합니다. 직접 `new` 한 객체에는 DI·AOP 가 적용되지 않습니다.

## 9. 테스트 포인트
Study #37 실험 체크리스트와 같습니다.
- [ ] 결합도 높은 클래스는 교체 입구(생성자 파라미터)가 없다
- [ ] DI 구조면 컨테이너 없이 가짜 구현으로 단위 테스트할 수 있다
- [ ] 컨테이너에서 꺼낸 빈에 의존성이 주입돼 있다
- [ ] 같은 빈을 두 번 꺼내면 같은 객체다 (싱글톤)
- [ ] 설정만 바꾸면 사용하는 코드 수정 없이 구현이 바뀐다

## 10. 트레이드오프/대안
- 장점: 결합도 감소, 교체·테스트 용이, 객체 관리 일원화, 스프링 다른 기능의 기반
- 단점: 조립이 코드에 드러나지 않아 동작 원리를 알아야 디버깅할 수 있고, 시작 시간이 늘어납니다.
- 대안: 직접 조립(수동 DI). 클래스가 적은 작은 프로그램에서는 충분합니다.

## 11. 참고자료
- Spring Framework Reference — Core Technologies  
  https://docs.spring.io/spring-framework/reference/core.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
- 2026-11-05 / 세부 개념 문서로 분리하고 개요 문서로 재작성 / Study #37
