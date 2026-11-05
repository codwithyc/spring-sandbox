# SpringCore

## 0. 문서 메타
- 문서명: Spring Core — IoC 컨테이너와 DI 가 왜 필요한가
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)
Spring Core 는 **IoC 컨테이너**를 중심으로 한 스프링 프레임워크의 기반 기능 묶음이다.
컨테이너가 설정 정보(`@Component`, `@Bean`)를 보고 객체(빈)를 **생성**하고, 객체 간 의존관계를 **주입(DI)** 하고, **생명주기를 관리**한다.

- **IoC 컨테이너**: 빈을 생성·보관하고, 의존관계를 주입하고, 생명주기를 관리하는 객체. 스프링에서는 `ApplicationContext` 가 이 역할을 한다.
- **빈(Bean)**: 컨테이너가 관리하는 객체.
- **IoC(제어의 역전)**: 객체를 만들고 연결하는 주도권이 개발자 코드에서 컨테이너로 넘어가는 것.
- **DI(의존성 주입)**: 객체가 일하는 데 필요한 다른 객체(의존성)를 바깥에서 넣어 주는 방식.

라이브러리 단위로는 `spring-core`(공통 유틸), `spring-beans`(빈 정의·팩토리), `spring-context`(`ApplicationContext`) 등을 묶어 부른다.
공식 문서의 *Core Technologies* 장이 이 범위다.

> 한 줄 요약: 객체의 **생성과 연결은 컨테이너가**, 객체의 **사용(메서드 호출)은 개발자 코드가** 맡는다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
자바에서 객체의 기능을 쓰려면 `new` 로 객체를 생성하고, 필요한 의존성을 연결한 뒤에 메서드를 호출해야 한다.
이때 **사용하는 쪽이 의존성을 직접 `new`** 하면 결합도가 높아진다.

```java
public class MemberService {
    private final MemoryMemberRepository repo = new MemoryMemberRepository();
}
```

- **교체가 퍼진다**: 저장소를 `JdbcMemberRepository` 로 교체하면 구현 클래스 이름을 직접 쓴 모든 클래스를 고쳐야 한다.
- **테스트가 어렵다**: 내부에서 구현이 고정돼 가짜 구현체로 바꿔 끼울 수 없다.
- **관리가 흩어진다**: 누가, 언제, 몇 개를 만들고 언제 정리하는지가 코드 곳곳에 퍼진다.

결합도가 높은지는 «저쪽 구현을 **교체**하면 이 파일도 고쳐야 하나?»로 판단한다.
구현 내부만 수정하고 메서드 시그니처가 같다면 쓰는 쪽은 바뀌지 않는다. 문제는 **교체**할 때 드러난다.

### 도입 이유
결합도를 낮추는 것은 **인터페이스에 의존 + 생성자로 주입받는 설계**다(DIP, OCP).
그러면 누군가는 바깥에서 객체를 만들어 넣어 줘야 하는데, Spring 없이는 그 조립 코드를 직접 짜야 한다.

```java
MemberRepository repo = new JdbcMemberRepository();
MemberService memberService = new MemberService(repo);
OrderService orderService = new OrderService(repo, memberService);
```

Spring Core 는 이 **조립 코드를 대신 실행**한다.
즉 Spring Core 가 결합도를 낮추는 것이 아니라, **결합도를 낮춘 구조를 현실적으로 유지할 수 있게** 해 준다.

### 미도입 시 리스크
- 클래스가 늘수록 조립 코드가 커지고, 생성 순서·중복 생성을 사람이 관리해야 한다.
- 조립 코드를 생략하고 각자 `new` 하면 다시 강한 결합으로 돌아간다.

## 3. 내부 동작 (How it works)
애플리케이션 시작 시(`SpringApplication.run()` 또는 `new AnnotationConfigApplicationContext(...)`) 컨테이너는 다음을 수행한다.

1. **찾기**: 설정 클래스의 `@Bean`, 컴포넌트 스캔으로 찾은 `@Component` 계열 클래스로 빈 정의(BeanDefinition)를 만든다.
2. **순서 정하기**: 생성자·`@Bean` 메서드 파라미터를 보고 의존관계를 파악한다.
3. **생성**: 리플렉션으로 생성자를 호출한다. `new` 가 사라지는 것이 아니라 컨테이너가 대신 한다.
4. **주입(DI)**: 먼저 만든 빈을 다음 빈의 생성자에 넣는다.
5. **보관**: 기본 스코프(싱글톤)면 하나만 만들어 보관하고, 요청마다 같은 객체를 돌려준다.

## 4. 핵심 구성요소/옵션
| 구성요소 | 의미 |
|---|---|
| `ApplicationContext` | IoC 컨테이너. 빈 생성·조회·주입·생명주기 관리 |
| `AnnotationConfigApplicationContext` | 애노테이션 설정 클래스로 컨테이너를 만드는 구현체 (학습 테스트에서 직접 사용) |
| `@Configuration` + `@Bean` | 빈을 메서드로 직접 등록 |
| `@Component` (`@Service`, `@Repository` …) | 컴포넌트 스캔으로 빈 등록 |
| 생성자 주입 | 의존성을 생성자 파라미터로 받는 방식. 필수 의존성 누락이 시작 시점에 드러난다 |

## 5. 프로젝트 사용 구간
- 운영 코드: `common` 의 `ApiEnvelopes`, `RequestIdFilter`, `TimeConfig`(`Clock` 빈) 등이 이미 컨테이너가 관리하는 빈이다.
- 학습 테스트: `study/core` 에서 Spring Boot 없이 `AnnotationConfigApplicationContext` 로 컨테이너를 직접 띄워 동작을 확인한다.

## 6. 프로젝트 정책 (필수)
- 함께 일하는 객체(서비스·저장소·외부 클라이언트)는 클래스 안에서 `new` 하지 않고 **생성자 주입**으로 받는다.
- 의존성 필드 타입은 가능하면 **인터페이스**로 둔다.
- 값 객체(`List`, DTO 등)는 직접 생성해도 된다.

## 7. 예시 코드
- 권장: 인터페이스 타입 필드 + 생성자 주입 (2장 «도입 이유» 위 코드의 `MemberService(MemberRepository repo)`)
- 비권장: 구현 클래스 타입 필드 + 내부 `new` (2장 «해결하려는 문제» 코드)

## 8. 예외/주의사항/보안
- 같은 타입의 빈이 둘 이상이면 어느 것을 넣을지 몰라 시작 시 에러가 난다 → `@Primary`, `@Qualifier` (후속 Study)
- 싱글톤 빈에 변경 가능한 상태(필드)를 두면 모든 사용자가 그 상태를 공유한다 → 스코프 (후속 Study)
- 단위 테스트가 쉬운 이유는 Spring 이 돌아서가 아니라 **DI 구조** 덕분이다. 단위 테스트는 컨테이너 없이 생성자로 가짜 객체를 넣는다.

## 9. 테스트 포인트
- [ ] 결합도 높은 클래스는 생성자 파라미터가 없고 필드 타입이 구현 클래스라 교체 입구가 없다
- [ ] DI 구조면 컨테이너 없이 가짜 구현체를 넣어 단위 테스트할 수 있다
- [ ] 컨테이너에서 꺼낸 빈에 의존성이 주입돼 있다
- [ ] 같은 빈을 두 번 꺼내면 같은 객체다 (싱글톤)
- [ ] 설정만 바꾸면 사용하는 코드 수정 없이 구현체가 바뀐다

## 10. 트레이드오프/대안
- 장점: 결합도 감소, 교체·테스트 용이, 객체 관리 일원화
- 단점: 컨테이너가 조립을 숨기므로 «어디서 무엇이 주입되는지» 코드만 보고 바로 보이지 않는다. 시작 시간이 늘어난다.
- 대안: 직접 조립(수동 DI, `main` 이나 팩토리 클래스). 클래스가 적은 작은 프로그램에서는 충분하다.

## 11. 참고자료
- Spring Framework Reference — Core Technologies: The IoC Container  
  https://docs.spring.io/spring-framework/reference/core/beans.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
