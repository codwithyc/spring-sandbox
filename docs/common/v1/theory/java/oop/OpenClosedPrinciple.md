# OpenClosedPrinciple

## 0. 문서 메타
- 문서명: OCP — 개방-폐쇄 원칙
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**OCP(Open-Closed Principle, 개방-폐쇄 원칙)** 는 SOLID 의 O 로,

> 소프트웨어 요소는 **확장에는 열려 있고, 변경에는 닫혀 있어야** 한다.

- **확장에 열려 있다**: 새 기능(새 구현)을 추가할 수 있다.
- **변경에 닫혀 있다**: 그때 기존 코드를 고치지 않는다.

예를 들어 저장 방식을 메모리에서 DB 로 바꿀 때, `JdbcMemberRepository` 를 **새로 추가**하는 것만으로 끝나고 `MemberService` 는 **한 줄도 고치지 않는** 상태가 OCP 를 지킨 상태입니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
기능을 바꿀 때마다 이미 잘 동작하던 코드를 고치면, 고친 곳마다 새 버그가 생길 위험이 있고 다시 테스트해야 합니다.

### 도입 이유
- 변경을 «새 코드 추가»로 바꿔서, 기존 코드의 안정성을 지킵니다.
- 기능이 늘어도 기존 클래스가 계속 커지지 않습니다.

### 미도입 시 리스크
- 요구가 바뀔 때마다 핵심 클래스를 열어 고치게 되고, 수정 범위와 회귀 버그가 커집니다.

## 3. 내부 동작 (How it works)

OCP 는 **다형성(인터페이스 + 구현)** 으로 실현합니다.

```java
public interface MemberRepository { void save(Member m); }
public class MemoryMemberRepository implements MemberRepository { ... }
public class JdbcMemberRepository   implements MemberRepository { ... }  // 확장: 추가만 함
```

그런데 다형성만으로는 OCP 가 완성되지 않습니다.

```java
public class MemberService {
//  private final MemberRepository repo = new MemoryMemberRepository();
    private final MemberRepository repo = new JdbcMemberRepository();   // 결국 여기를 고쳐야 함
}
```

구현을 바꾸려면 **누군가는 «어떤 구현을 쓸지» 코드를 고쳐야** 합니다. 그 «누군가»를 사용하는 클래스 밖으로 빼내야 OCP 가 지켜집니다.
Spring 에서는 컨테이너(설정·빈 등록)가 그 역할을 맡습니다. → `spring/core/IocContainer.md`

## 4. 핵심 구성요소/옵션

| 요소 | OCP 에서의 역할 |
|---|---|
| 인터페이스 | 바뀌지 않는 약속 — 변경에 닫힌 부분 |
| 구현 클래스 | 새로 추가하는 부분 — 확장에 열린 부분 |
| 조립 설정(컨테이너) | «무엇을 쓸지» 결정을 사용하는 쪽 밖으로 뺀 곳 |

## 5. 프로젝트 사용 구간
- 저장소·외부 연동 구현을 교체하거나 추가할 때, 사용하는 서비스는 수정하지 않고 빈 등록만 바꾸는 것을 목표로 합니다.

## 6. 프로젝트 정책 (필수)
- 구현 교체를 위해 서비스 클래스를 고쳐야 한다면, 결합도 문제로 보고 구조를 먼저 점검합니다. → `Coupling.md`

## 7. 예시 코드

```java
@Configuration
class AppConfig {
    @Bean MemberRepository memberRepository() { return new JdbcMemberRepository(); } // 바뀌는 곳은 여기 한 줄
    @Bean MemberService memberService(MemberRepository repo) { return new MemberService(repo); }
}
```

## 8. 예외/주의사항/보안
- 모든 변경을 «추가만으로» 처리할 수는 없습니다. 약속(인터페이스) 자체가 바뀌는 요구는 기존 코드 수정이 필요합니다.
- OCP 를 미리 과하게 적용해 쓰이지 않는 확장 지점을 만들지 않습니다.

## 9. 테스트 포인트
- [ ] 설정만 바꿨을 때 서비스 코드 수정 없이 다른 구현이 주입된다
- [ ] 새 구현 클래스를 추가해도 기존 테스트는 그대로 통과한다

## 10. 트레이드오프/대안
- 확장 지점(인터페이스)을 둘수록 구조가 유연해지지만 복잡도가 오릅니다. 실제로 바뀌는 곳에만 둡니다.

## 11. 참고자료
- Bertrand Meyer — Object-Oriented Software Construction (1988)
- Robert C. Martin — The Open-Closed Principle (1996)

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
