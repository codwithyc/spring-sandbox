# NewOperator

## 0. 문서 메타
- 문서명: `new` 연산자 — 객체 생성
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

`new` 는 클래스(설계도)로부터 **객체(실물)를 생성**하는 자바 연산자입니다.
메모리를 확보하고, 생성자를 실행하고, 만들어진 객체의 참조를 돌려줍니다.

```java
MemberRepository repo = new MemoryMemberRepository();
//    참조 변수       =  객체 생성(new) + 생성자 호출
```

> 한 줄 요약: `new` 는 **틀(클래스)로 실물(객체)을 하나 찍어내는 동작**입니다.

`new` 는 객체를 **만드는** 것까지만 합니다. 객체에게 일을 시키는 것은 그다음의 **메서드 호출**(`repo.save(...)`)입니다.

| 단계 | 코드 | 이름 |
|---|---|---|
| ① 만든다 | `new MemberService(...)` | 객체 생성 |
| ② 연결한다 | 만든 `repo` 를 `service` 에 넘김 | 의존관계 주입 |
| ③ 쓴다 | `service.join(member)` | 메서드 호출 |

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
클래스는 설계도일 뿐이라 그 자체로는 상태를 담거나 동작할 수 없습니다.
인스턴스 메서드를 호출하려면 그 메서드를 실행할 **대상 객체**가 메모리에 있어야 합니다.

### 도입 이유
- 객체마다 독립된 상태(필드 값)를 가진 실물을 만들기 위해 필요합니다.
- 생성자를 통해 «올바른 초기 상태»로 시작하는 것을 보장합니다.

### 미도입 시 리스크
- 객체 없이 인스턴스 메서드를 부를 수 없습니다. 참조가 `null` 이면 `NullPointerException` 이 납니다.

## 3. 내부 동작 (How it works)

`new MemoryMemberRepository()` 한 줄에서 일어나는 일입니다.

1. **클래스 로딩 확인**: `MemoryMemberRepository` 클래스가 아직 로드되지 않았다면 로드합니다.
2. **메모리 할당**: 힙에 객체 크기만큼 공간을 잡습니다.
3. **기본값 초기화**: 모든 필드를 기본값(`0`, `false`, `null`)으로 채웁니다.
4. **생성자 실행**: 부모 생성자(`super()`)부터 차례로 실행하고, 필드 초기화 식과 생성자 본문을 실행합니다.
5. **참조 반환**: 만들어진 객체의 참조를 돌려주고, 변수에 담깁니다.

더 이상 어떤 변수도 가리키지 않는 객체는 GC(가비지 컬렉터)가 나중에 정리합니다.

### 클래스 로딩과 `new` 는 다릅니다
- **클래스 로딩**: JVM 이 `.class` 를 처음 필요할 때 **한 번** 메모리에 올림 (자동) → `java/jvm/Jvm.md`
- **`new`**: 올라온 클래스 정보로 힙에 **객체를 만들고 주소를 돌려줌** (내 코드가, 할 때마다)

JVM 이 대신 객체를 만들어 주지는 않습니다. `new` 를 안 하면 아무것도 생기지 않고 변수는 `null` 입니다.

### `new` 는 «감싸기»가 아니라 «만들고 주소 주기»
```text
MemoryPatientRepository repository = new MemoryPatientRepository();
       스택: 주소를 받는 자리      ←    힙: 실물을 만들고 주소를 돌려줌
```
- 변수 선언은 **화살표를 놓을 자리**만 만들고, `new` 가 **화살표가 가리킬 실물**을 만듭니다.
- 객체가 힙에 생기는 이유(메서드가 끝나도 살아야 하고, 여럿이 공유해야 함)는 → `java/jvm/MemoryArea.md`
- «감싼다»는 표현은 `Integer` 같은 래퍼 클래스에 씁니다 → `java/type/PrimitiveAndWrapper.md`

### `new` 없이 필드만 선언하면

| 선언 | 언제 알게 되나 | 결과 |
|---|---|---|
| `private final MemoryPatientRepository repository;` | 코드를 쓰는 순간 | 컴파일 에러 `might not have been initialized` |
| `private MemoryPatientRepository repository;` | 실행해서 호출하는 순간 | `null` → `NullPointerException` |

`final` 을 붙이면 같은 실수를 더 빨리 발견합니다. → `java/keyword/Final.md`

### 실행 확인 (NewDemo)
```text
2) 변수만 선언하고 new 안 함 → empty = null (아무것도 안 생김)
3) 첫 번째 new
   ★ [클래스 로딩] … 딱 한 번만
   ● [new] 기록부 객체 #1 생성 @65466a6a / names @4ddced80
4) 두 번째 new — ★ 없음
   ● [new] 기록부 객체 #2 생성 @1c93084c / names @6ef888f6
5) reception.count() = 1, clinic.count() = 0   ← 다른 객체
6) shared == reception → true, shared.count() = 1   ← 같은 객체를 가리키면 공유
7) empty.save(...) → NullPointerException
```

## 4. 핵심 구성요소/옵션

| 객체를 얻는 방법 | 설명 |
|---|---|
| `new` | 가장 기본. 호출하는 쪽이 **구체 클래스 이름**을 알아야 함 |
| 정적 팩토리 메서드 | `List.of(...)`, `Clock.systemUTC()` — 내부에서 `new` 를 대신 해 줌 |
| 리플렉션 | `Constructor.newInstance(...)` — 클래스 정보를 보고 런타임에 생성. **Spring 컨테이너가 쓰는 방식** |
| 복제·역직렬화 | `clone()`, 역직렬화로 생성 |

## 5. 프로젝트 사용 구간
- 값 객체(`List`, `Map`, DTO, 응답 객체)는 필요한 곳에서 직접 `new` 합니다.
- 함께 일하는 객체(서비스·저장소·외부 클라이언트)는 직접 `new` 하지 않고 **컨테이너가 생성해서 주입**하게 합니다. → `spring/core/DependencyInjection.md`
- Spring 을 써도 `new` 가 사라지는 것은 아닙니다. 컨테이너가 리플렉션으로 생성자를 호출해 **대신** 만듭니다.

## 6. 프로젝트 정책 (필수)
- 클래스 안에서 협력 객체를 `new` 하지 않습니다. 이것이 결합도를 높이는 첫 번째 신호입니다. → `Coupling.md`

## 7. 예시 코드

```java
// 비권장: 서비스가 어떤 저장소를 쓸지까지 직접 정함
public class MemberService {
    private final MemoryMemberRepository repo = new MemoryMemberRepository();
}

// 권장: 서비스는 받기만 하고, 생성은 바깥(컨테이너)이 함
public class MemberService {
    private final MemberRepository repo;
    public MemberService(MemberRepository repo) { this.repo = repo; }
}
```

`new` 를 쓰는 쪽은 **구체 클래스 이름**을 반드시 적어야 합니다. 그래서 «누가 `new` 를 하느냐»가 곧 «누가 구현을 선택하느냐»입니다.

## 8. 예외/주의사항/보안
- 인터페이스와 추상 클래스는 `new` 할 수 없습니다 (`new MemberRepository()` → 컴파일 에러).
- 생성자에서 무거운 작업(DB 연결, 네트워크 호출)을 하면 객체를 만들 때마다 비용이 듭니다.
- 같은 역할의 객체를 여러 곳에서 각자 `new` 하면, 하나만 있어야 할 객체가 여러 개 생깁니다.

## 9. 테스트 포인트
- [ ] `new` 를 두 번 하면 서로 다른 객체가 만들어진다(`isNotSameAs`)
- [ ] 클래스 안에서 협력 객체를 `new` 하면 바깥에서 다른 구현으로 바꿔 넣을 방법이 없다
- [ ] 컨테이너에서 꺼낸 빈은 내가 `new` 하지 않았는데도 의존성이 채워져 있다

## 10. 트레이드오프/대안
- `new` 는 단순하고 빠르며 코드만 보고 무엇이 만들어지는지 바로 압니다.
- 대신 호출하는 쪽이 구현에 묶입니다. 교체 가능성이 있는 협력 객체는 DI 로 넘기고, 바뀔 일이 없는 값 객체는 `new` 로 둡니다.

## 11. 참고자료
- The Java Tutorials — Creating Objects  
  https://docs.oracle.com/javase/tutorial/java/javaOO/objectcreation.html
- Java Language Specification §15.9 Class Instance Creation Expressions  
  https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html#jls-15.9

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
- 2026-11-09 / 클래스 로딩과의 차이, 주소 반환, new 없이 선언 시 결과, 실행 확인 추가 / Study #37
