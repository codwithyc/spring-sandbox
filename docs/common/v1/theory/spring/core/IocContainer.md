# IocContainer

## 0. 문서 메타
- 문서명: IoC 컨테이너 — `ApplicationContext`
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**IoC 컨테이너**는 빈(Spring 이 관리하는 객체)을 **생성하고, 보관하고, 의존관계를 주입하고, 생명주기를 관리하는 객체**입니다.
스프링에서는 `ApplicationContext` 가 이 역할을 합니다.

«컨테이너(container)»는 말 그대로 **담는 그릇**입니다. 다만 단순 보관함이 아니라, 담긴 객체를 **관리까지 하는 그릇**입니다.

> 한 줄 요약: 개발자가 `main` 에 직접 짜던 **조립 코드를 대신 실행해 주는 객체**입니다.

### 비유
| 비유 | Spring | 하는 일 |
|---|---|---|
| 커피머신, 정수기 | 빈 (`MemberService`, `MemberRepository`) | 실제로 일하는 객체 — **관리받는 대상** |
| 가게 매니저 | IoC 컨테이너 (`ApplicationContext`) | 기계를 조립(생성)하고, 호스를 꽂고(DI), 켜고 끔(생명주기) — **관리하는 주체** |
| 매장 운영 매뉴얼 | Spring Core | 매니저가 일하는 방식과 도구를 정해 둔 기술 묶음 |
| 손님 | 개발자 코드 | 준비된 기계의 버튼만 누름(메서드 호출) |

### «컨테이너»라는 말의 다른 뜻과 구분
| | Spring IoC 컨테이너 | 서블릿 컨테이너 | Docker 컨테이너 |
|---|---|---|---|
| 담는 것 | 자바 객체(빈) | 서블릿(HTTP 요청 처리 객체) | 프로그램 전체(앱 + JDK + 라이브러리) |
| 동작 위치 | 내 자바 프로그램 안 | 내 자바 프로그램 안 (톰캣) | 운영체제 위 |
| 하는 일 | 객체 생성·주입·생명주기 관리 | HTTP 요청을 받아 서블릿에 전달 | 앱을 격리해 어디서든 같게 실행 |

실무 구조는 **Docker 컨테이너 안 → JVM → Spring 앱 → IoC 컨테이너 안 → 빈들** 순서로 겹쳐 있습니다.
노트에서는 헷갈리지 않게 «IoC 컨테이너»라고 붙여 씁니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
결합도를 낮추려고 «인터페이스에 의존 + 생성자로 받기»로 바꾸면, 누군가는 바깥에서 객체를 만들어 넣어야 합니다.

```java
public class Main {
    public static void main(String[] args) {
        MemberRepository repo = new JdbcMemberRepository();                 // 1. 의존성 없는 것부터
        MemberService memberService = new MemberService(repo);             // 2. 만든 걸 넣어서
        OrderService orderService = new OrderService(repo, memberService);
        memberService.join(new Member("kim"));                              // 3. 이제야 사용
    }
}
```

클래스가 수백 개면 이 조립 코드도 수백 줄이 되고, 생성 순서를 맞추고 같은 객체를 두 번 만들지 않게 하는 일까지 사람이 해야 합니다.

### 도입 이유
- 조립 코드를 컨테이너가 설정 정보를 보고 **자동으로 실행**합니다.
- 생성·개수(싱글톤)·초기화·종료를 **한곳에서** 관리합니다.

### 미도입 시 리스크
- 조립 코드가 커지고 실수가 늘어나며, 결국 각자 `new` 하는 강한 결합으로 돌아가기 쉽습니다.

## 3. 내부 동작 (How it works)

애플리케이션이 시작될 때 컨테이너가 하는 일입니다(위 `main` 과 같은 일).

1. **찾기**: 설정 클래스의 `@Bean` 메서드와, 컴포넌트 스캔으로 찾은 `@Component` 계열 클래스로 **빈 정의(BeanDefinition)** 목록을 만듭니다.
2. **순서 정하기**: 생성자·`@Bean` 메서드 파라미터를 보고 «`MemberService` 는 `MemberRepository` 가 먼저 필요하다»를 파악합니다.
3. **만들기**: 리플렉션으로 생성자를 호출합니다. `new` 가 사라지는 것이 아니라 컨테이너가 대신 합니다. → `java/oop/NewOperator.md`
4. **넣기**: 먼저 만든 빈을 다음 빈의 생성자에 넣습니다. 이것이 **DI** 입니다. → `DependencyInjection.md`
5. **보관하기**: 만든 빈을 컨테이너 안에 저장하고, 요청할 때마다 **같은 객체**를 돌려줍니다(기본 스코프: 싱글톤).
6. **종료**: 컨테이너가 닫힐 때 빈의 정리 콜백(`@PreDestroy`)을 호출합니다. (후속 Study: 생명주기)

## 4. 핵심 구성요소/옵션

| 타입 | 설명 |
|---|---|
| `BeanFactory` | 컨테이너의 최상위 인터페이스. 빈 생성·조회·주입의 기본 기능 |
| `ApplicationContext` | `BeanFactory` 를 확장한 실사용 컨테이너. 이벤트, 메시지, 리소스, 환경(프로파일) 기능 추가 |
| `AnnotationConfigApplicationContext` | 애노테이션 설정 클래스로 컨테이너를 만드는 구현체 |
| `getBean(타입)` | 컨테이너에서 빈을 꺼냄 |
| `SpringApplication.run()` | Spring Boot 가 컨테이너를 만들고 시작하는 진입점 |

```java
// 1. 컨테이너 생성: 설정 정보를 보고 빈을 만들고 연결해 둠
ApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
// 2. 준비된 빈을 꺼냄
MemberService service = ctx.getBean(MemberService.class);
// 3. 메서드 호출
service.join(member);
```

## 5. 프로젝트 사용 구간
- 운영 코드는 `SpringSandboxApplication` 의 `SpringApplication.run()` 이 컨테이너를 만듭니다. 평소에는 컨테이너를 만드는 코드가 보이지 않습니다.
- 학습 테스트에서는 Spring Boot 없이 `AnnotationConfigApplicationContext` 로 컨테이너를 직접 만들어 동작을 확인합니다.

## 6. 프로젝트 정책 (필수)
- 운영 코드에서 `getBean()` 으로 빈을 직접 꺼내 쓰지 않습니다. 필요한 빈은 생성자로 주입받습니다. `getBean()` 은 학습 테스트에서 컨테이너 동작을 확인할 때만 씁니다.

## 7. 예시 코드

```java
@Configuration
class AppConfig {
    @Bean
    MemberRepository memberRepository() { return new MemoryMemberRepository(); }

    @Bean
    MemberService memberService(MemberRepository repo) { return new MemberService(repo); }
}
```

`new` 는 설정 클래스 안에만 있고, `MemberService` 는 받기만 합니다. 구현 교체는 이 설정만 바꾸면 됩니다.

## 8. 예외/주의사항/보안
- 컨테이너는 설정 정보(`@Bean`, `@Component`)가 있는 클래스만 관리합니다. 표시하지 않은 클래스는 빈이 아닙니다.
- 주입할 빈을 찾지 못하거나 같은 타입이 둘 이상이면 **시작 시점에** 에러가 납니다. 실행 중에 터지는 것보다 빨리 알 수 있습니다.
- 학습 테스트에서 직접 만든 컨테이너는 `close()` 하거나 try-with-resources 로 닫습니다.

## 9. 테스트 포인트
- [ ] `getBean(MemberService.class)` 로 꺼낸 서비스에 저장소가 주입돼 있다 (내가 `new` 하지 않았다)
- [ ] 서비스에 꽂힌 저장소와 `getBean(MemberRepository.class)` 이 같은 객체다
- [ ] 같은 빈을 두 번 꺼내면 같은 객체다 (`isSameAs`)
- [ ] 설정 클래스만 바꾸면 다른 구현이 주입된다

## 10. 트레이드오프/대안
- 장점: 조립 자동화, 객체 관리 일원화, 결합도 낮은 구조 유지
- 단점: 조립 과정이 코드에 드러나지 않아 «무엇이 어디에 주입되는지» 따로 확인해야 하고, 시작 시간이 늘어납니다.
- 대안: 직접 조립(`main`, 팩토리 클래스). 작은 프로그램에서는 충분합니다.

## 11. 참고자료
- Spring Framework Reference — Introduction to the Spring IoC Container and Beans  
  https://docs.spring.io/spring-framework/reference/core/beans/introduction.html
- Spring Framework Reference — Container Overview  
  https://docs.spring.io/spring-framework/reference/core/beans/basics.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
