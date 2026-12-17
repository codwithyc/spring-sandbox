# InversionOfControl

## 0. 문서 메타
- 문서명: IoC — 제어의 역전
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**IoC(Inversion of Control, 제어의 역전)** 는 프로그램의 흐름 일부에 대한 **주도권(제어)이 개발자 코드에서 프레임워크로 넘어가는 것**입니다.

Spring Core 에서 가장 중요한 역전은 **객체의 생성과 연결**입니다.

| | 주도권이 개발자에게 (전통적) | 주도권이 컨테이너에게 (IoC) |
|---|---|---|
| 객체 생성 | 내가 `new` | 컨테이너가 생성 |
| 의존성 연결 | 내가 골라서 넘김 | 컨테이너가 골라서 주입 |
| 언제 만들고 정리하나 | 내가 결정 | 컨테이너가 결정 |
| 내 코드의 역할 | 만들고 + 연결하고 + 사용 | **사용만** |

> 한 줄 요약: «내가 만들어 쓰던 것»을 «**받아서 쓰는 것**»으로 뒤집는 것입니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
사용하는 쪽이 생성과 연결까지 쥐고 있으면, 사용하는 쪽이 구현을 선택하게 되고 결합도가 높아집니다. → `java/oop/Coupling.md`

### 도입 이유
- 생성·연결의 책임을 컨테이너로 옮겨 **«만드는 책임»과 «쓰는 책임»을 분리**합니다.
- 사용하는 클래스는 자기 역할(비즈니스 로직)에만 집중합니다.

### 미도입 시 리스크
- 모든 클래스가 자기 의존성을 직접 만들거나, 거대한 조립 코드를 사람이 관리해야 합니다.

## 3. 내부 동작 (How it works)

### 라이브러리와 프레임워크의 차이
- **라이브러리**: 내 코드가 라이브러리를 **부릅니다**. 흐름의 주도권은 나에게 있습니다. (`List.of(...)`)
- **프레임워크**: 프레임워크가 내 코드를 **부릅니다**. 흐름의 주도권은 프레임워크에 있습니다. (Spring 이 내 생성자를 호출하고, 요청이 오면 내 컨트롤러 메서드를 호출)

이것을 «할리우드 원칙(Don't call us, we'll call you)» 이라고도 부릅니다.

### Spring 에서의 IoC 흐름
1. 개발자는 클래스와 «무엇이 필요한지»(생성자 파라미터)만 적습니다.
2. 컨테이너가 시작하면서 객체를 만들고, 필요한 것을 찾아 넣습니다(DI).
3. 개발자 코드는 완성된 객체를 받아 메서드를 호출합니다.

## 4. 핵심 구성요소/옵션

| 개념 | 관계 |
|---|---|
| IoC | 넓은 원칙: 제어 주도권을 프레임워크로 넘김 |
| DI | IoC 를 실현하는 **방법 중 하나**: 의존성을 바깥에서 주입 → `DependencyInjection.md` |
| IoC 컨테이너 | IoC 를 실제로 수행하는 객체 (`ApplicationContext`) → `IocContainer.md` |

IoC 의 다른 예로는 템플릿 메서드 패턴, 이벤트 콜백, 서블릿 컨테이너가 서블릿을 호출하는 것 등이 있습니다.

## 5. 프로젝트 사용 구간
- 빈의 생성·주입: 컨테이너가 담당합니다.
- 요청 처리: `DispatcherServlet` 이 컨트롤러를 호출하고, `GlobalExceptionHandler` 도 예외가 나면 프레임워크가 호출합니다.
- 필터: `RequestIdFilter` 의 `doFilterInternal` 도 서블릿 컨테이너가 호출합니다.

## 6. 프로젝트 정책 (필수)
- 운영 코드에서 협력 객체를 직접 만들거나 `getBean()` 으로 찾아오지 않습니다. «받아서 쓰는» 구조를 유지합니다.

## 7. 예시 코드

```java
// 제어가 개발자에게: 내가 만들고, 내가 연결
MemberService service = new MemberService(new MemoryMemberRepository());

// 제어가 컨테이너에게: 필요한 것만 선언하고, 받아서 씀
@Service
public class MemberService {
    private final MemberRepository repo;
    public MemberService(MemberRepository repo) { this.repo = repo; }
}
```

## 8. 예외/주의사항/보안
- IoC 와 DI 를 같은 말로 쓰는 경우가 많지만, IoC 가 더 넓은 개념입니다.
- 주도권이 넘어간 만큼 «언제 무엇이 호출되는지»를 프레임워크 규칙(생명주기)으로 이해해야 합니다.

## 9. 테스트 포인트
- [ ] 테스트 코드에서 `new` 하지 않은 서비스가 컨테이너에서 완성된 상태로 나온다
- [ ] 컨테이너가 내 생성자를 호출한다 (생성자에 로그나 카운터를 두고 확인)

## 10. 트레이드오프/대안
- 장점: 책임 분리, 결합도 감소
- 단점: 흐름이 코드에 드러나지 않아 처음에는 «마법»처럼 느껴집니다. 프레임워크 동작 원리를 알아야 디버깅할 수 있습니다.

## 11. 참고자료
- Martin Fowler — Inversion of Control  
  https://martinfowler.com/bliki/InversionOfControl.html
- Spring Framework Reference — The IoC Container  
  https://docs.spring.io/spring-framework/reference/core/beans.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
