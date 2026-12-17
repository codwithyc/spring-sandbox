# DependencyInjection

## 0. 문서 메타
- 문서명: DI — 의존성 주입
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**DI(Dependency Injection, 의존성 주입)** 는 객체가 일하는 데 필요한 다른 객체(의존성)를 **스스로 만들지 않고 바깥에서 넣어 받는 방식**입니다.
Spring 에서는 IoC 컨테이너가 필요한 빈을 찾아 넣어 줍니다.

> 한 줄 요약: **«연결해 준다»** 와 **«갈아 끼울 수 있게 해 준다»** 두 가지 역할을 합니다.

### 비유
커피머신(`MemberService`)은 물(`MemberRepository`)이 있어야 커피를 뽑습니다.
DI 는 커피머신에 **물 호스를 꽂아 주는 일**입니다.

- 호스가 안 꽂혀 있으면 커피를 못 뽑습니다 → 의존성이 없으면 `NullPointerException`.
- 커피머신이 «물 들어오는 구멍»(인터페이스)만 갖고 있으면 정수기를 꽂든 생수통을 꽂든 **커피머신을 뜯지 않고** 바꿀 수 있습니다.
- 정수기가 커피머신 안에 용접돼 있으면(내부에서 `new`) 물을 바꿀 때마다 커피머신을 뜯어야 합니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
객체가 의존성을 직접 `new` 하면 구현에 묶이고(강한 결합), 테스트에서 가짜로 바꿀 수 없습니다.

### 도입 이유
- **교체**: 사용하는 코드를 고치지 않고 구현을 바꿉니다(OCP). → `java/oop/OpenClosedPrinciple.md`
- **테스트**: 생성자로 가짜 구현을 넣어 단위 테스트합니다. **단위 테스트가 쉬운 건 Spring 이 돌아서가 아니라 DI 구조 덕분**입니다.
- **명확성**: 생성자만 보면 이 클래스가 무엇에 의존하는지 보입니다.

### 미도입 시 리스크
- 구현 교체 시 수정 범위가 퍼지고, 테스트에 진짜 DB·외부 서버가 필요해집니다.

## 3. 내부 동작 (How it works)

1. 컨테이너가 빈을 만들 때 생성자 파라미터 타입(`MemberRepository`)을 봅니다.
2. 그 타입에 맞는 빈을 컨테이너에서 찾습니다. 인터페이스 타입이면 그 구현 빈을 찾습니다.
3. 찾은 빈을 생성자에 넣어 객체를 만듭니다.
4. 맞는 빈이 없으면 → 시작 시 에러(`NoSuchBeanDefinitionException`). 둘 이상이면 → 시작 시 에러(`NoUniqueBeanDefinitionException`).

Spring 4.3 부터 **생성자가 하나뿐이면 `@Autowired` 를 생략**해도 생성자 주입이 됩니다.

## 4. 핵심 구성요소/옵션

| 주입 방식 | 코드 | 특징 |
|---|---|---|
| **생성자 주입 (권장)** | `MemberService(MemberRepository repo)` | `final` 가능(불변), 필수 의존성 누락이 시작 시 드러남, 컨테이너 없이 테스트 가능 |
| 세터 주입 | `@Autowired void setRepo(MemberRepository repo)` | 선택적 의존성·나중에 바꿀 의존성에 사용. 주입 전 상태가 존재 |
| 필드 주입 | `@Autowired private MemberRepository repo;` | 짧지만 `final` 불가, 컨테이너 없이 테스트할 때 넣을 방법이 없음. 비권장 |

(주입 방식 비교 실험은 후속 Study: 3.2 생성자·세터·필드 주입)

## 5. 프로젝트 사용 구간
- `ApiEnvelopes` 가 `Clock` 을 생성자로 받습니다. `TimeConfig` 가 `Clock` 빈을 제공하고, 테스트에서는 고정 시계를 넣을 수 있습니다.

## 6. 프로젝트 정책 (필수)
- **생성자 주입만 사용합니다.** 의존성 필드는 `private final` 로 둡니다.
- 필드 주입(`@Autowired` 필드)은 쓰지 않습니다. 테스트 클래스의 `@Autowired` 는 예외입니다.
- 협력 객체의 타입은 가능하면 인터페이스로 둡니다.

## 7. 예시 코드

```java
@Service
public class MemberService {
    private final MemberRepository repo;          // ① 인터페이스만 안다

    public MemberService(MemberRepository repo) { // ② 밖에서 받는다 (@Autowired 생략)
        this.repo = repo;
    }

    public void join(Member member) {             // ③ 받은 것을 쓰기만 한다
        repo.save(member);
    }
}
```

```java
// 테스트: Spring 없이 가짜를 넣는다
MemberService service = new MemberService(new FakeMemberRepository());
```

## 8. 예외/주의사항/보안
- 생성자 파라미터가 너무 많아지면(5개 이상 등) 클래스가 너무 많은 일을 한다는 신호입니다.
- 순환 의존(A → B → A)은 생성자 주입에서 시작 시 에러로 드러납니다. 구조를 바꿔 해결합니다.
- 같은 타입의 빈이 둘 이상이면 `@Primary` 나 `@Qualifier` 로 정합니다 (후속 Study: 4.3).

## 9. 테스트 포인트
- [ ] DI 구조면 컨테이너 없이 가짜 구현을 생성자로 넣어 단위 테스트할 수 있다
- [ ] 컨테이너에서 꺼낸 서비스에 저장소 빈이 주입돼 있다
- [ ] 같은 타입의 빈이 둘이면 시작 시 `NoUniqueBeanDefinitionException` 이 난다
- [ ] 주입할 빈이 없으면 시작 시 `NoSuchBeanDefinitionException` 이 난다

## 10. 트레이드오프/대안
- 장점: 교체 쉬움, 테스트 쉬움, 의존관계가 생성자에 드러남
- 단점: 조립이 바깥(컨테이너)에 있어서, 실제 어떤 구현이 들어왔는지는 설정을 따라가 봐야 압니다.
- 대안: 서비스 로케이터(`getBean()` 으로 직접 찾아오기). 클래스가 컨테이너에 의존하게 되어 권장하지 않습니다.

## 11. 참고자료
- Spring Framework Reference — Dependency Injection  
  https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html
- Martin Fowler — Inversion of Control Containers and the Dependency Injection pattern  
  https://martinfowler.com/articles/injection.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
