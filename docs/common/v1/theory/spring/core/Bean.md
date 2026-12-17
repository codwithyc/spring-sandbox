# Bean

## 0. 문서 메타
- 문서명: 빈(Bean) — 컨테이너가 관리하는 객체
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**빈(Bean)** 은 Spring IoC 컨테이너가 **생성하고, 보관하고, 의존관계를 주입하고, 생명주기를 관리하는 객체**입니다.

빈이라고 특별한 종류의 객체가 있는 것은 아닙니다. 평범한 자바 객체인데 **누가 관리하느냐**가 다릅니다.

| | 일반 객체 | 빈 |
|---|---|---|
| 누가 만드나 | 개발자가 `new` | 컨테이너가 (리플렉션으로) |
| 의존성 연결 | 개발자가 직접 넘김 | 컨테이너가 주입 |
| 몇 개 | 만든 만큼 | 기본 하나(싱글톤) |
| 언제 정리되나 | 참조가 없어지면 GC | 컨테이너가 닫힐 때 정리 콜백 후 |

> 한 줄 요약: 클래스는 개발자가 쓰고, **그 객체를 컨테이너가 맡아 관리하면 빈**입니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
협력 객체를 각자 `new` 하면 결합도가 높아지고, 하나만 있어야 할 객체가 여러 개 생기며, 생성·정리 시점이 흩어집니다.

### 도입 이유
- 컨테이너에 맡긴 객체끼리는 **주입으로 연결**되므로 결합도를 낮출 수 있습니다.
- 기본 싱글톤이라 같은 역할의 객체를 **하나만 만들어 공유**합니다.
- 초기화·종료를 컨테이너가 정해진 시점에 처리합니다.

### 미도입 시 리스크
- 컨테이너가 모르는 객체에는 DI, AOP(`@Transactional` 등)가 적용되지 않습니다.

## 3. 내부 동작 (How it works)

1. 컨테이너는 설정 정보로 **빈 정의(BeanDefinition)** 를 먼저 만듭니다. 빈 정의에는 «어떤 클래스로, 어떤 이름으로, 어떤 스코프로, 어떤 의존성을 넣어 만들지»가 담깁니다.
2. 빈 정의를 바탕으로 객체를 만들고 의존성을 주입한 뒤, 컨테이너 안에 **이름 → 객체**로 보관합니다.
3. `getBean(타입)` 이나 주입 요청이 오면 보관해 둔 객체를 돌려줍니다.

## 4. 핵심 구성요소/옵션

| 항목 | 내용 |
|---|---|
| 등록 방법 ① | `@Configuration` 클래스의 `@Bean` 메서드 — 메서드 반환 객체가 빈. 외부 라이브러리 객체 등록에 적합 |
| 등록 방법 ② | `@Component`, `@Service`, `@Repository`, `@Controller` — 컴포넌트 스캔으로 자동 등록 |
| 빈 이름 | `@Bean` 은 메서드 이름, `@Component` 는 클래스 이름의 첫 글자를 소문자로 (`memberService`) |
| 스코프 | 기본 `singleton`. 그 외 `prototype`, `request`, `session` (후속 Study) |
| 조회 | 타입으로(`getBean(MemberService.class)`) 또는 이름으로 |

## 5. 프로젝트 사용 구간
- `common` 의 `ApiEnvelopes`(`@Component`), `RequestIdFilter`, `GlobalExceptionHandler`, `TimeConfig` 의 `Clock`(`@Bean`) 이 빈입니다. → `spring/annotation/Component.md`

## 6. 프로젝트 정책 (필수)
- 협력 객체(서비스·저장소·클라이언트·필터)는 빈으로 등록하고 주입받습니다.
- 값 객체·DTO·엔티티는 빈이 아닙니다. 필요한 곳에서 직접 만듭니다.
- 싱글톤 빈에는 요청마다 바뀌는 상태(필드)를 두지 않습니다.

## 7. 예시 코드

```java
// 방법 ①: 설정 클래스에서 직접 등록
@Configuration
class AppConfig {
    @Bean
    MemberRepository memberRepository() { return new MemoryMemberRepository(); }
}

// 방법 ②: 클래스에 표시해 스캔으로 등록
@Service
public class MemberService {
    private final MemberRepository repo;
    public MemberService(MemberRepository repo) { this.repo = repo; }
}
```

## 8. 예외/주의사항/보안
- 직접 `new` 한 객체는 같은 클래스라도 빈이 아닙니다. 주입도 AOP 도 적용되지 않습니다.
- 싱글톤 빈의 변경 가능한 필드는 모든 요청이 공유하므로 동시성 버그가 납니다.
- 같은 타입의 빈이 둘 이상이면 타입으로 주입할 때 에러가 납니다 → `@Primary`, `@Qualifier` (후속 Study)

## 9. 테스트 포인트
- [ ] 같은 빈을 두 번 꺼내면 같은 객체다 (싱글톤)
- [ ] 직접 `new` 한 객체와 컨테이너에서 꺼낸 빈은 다른 객체다
- [ ] `@Bean` 메서드 이름이 빈 이름이 된다 (`getBean("memberRepository")`)

## 10. 트레이드오프/대안
- 모든 객체를 빈으로 만들 필요는 없습니다. 교체·공유·생명주기 관리가 필요한 협력 객체만 빈으로 둡니다.

## 11. 참고자료
- Spring Framework Reference — Bean Overview  
  https://docs.spring.io/spring-framework/reference/core/beans/definition.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
