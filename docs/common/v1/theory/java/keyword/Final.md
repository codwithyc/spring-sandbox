# Final

## 0. 문서 메타
- 문서명: `final` 키워드 — 다시 바꿀 수 없게 고정하기
- 버전: v1
- 작성일: 2026-11-06
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/why/tight/MemoryPatientRepository.java`
- 관련 이슈/PR: #37

## 1. 정의 (What)

`final` 은 «한 번 정하면 **다시 바꿀 수 없다**»는 뜻의 키워드입니다.
붙는 위치에 따라 **무엇을** 바꿀 수 없는지가 달라집니다.

| 붙는 곳 | 바꿀 수 없는 것 | 예 |
|---|---|---|
| 지역 변수 | 변수에 다른 값을 다시 대입 | `final int max = 10;` |
| 파라미터 | 메서드 안에서 파라미터에 다른 값을 대입 | `void save(final String name)` |
| **필드** | 필드에 다른 값을 다시 대입. 선언 시나 생성자에서 **반드시 한 번** 초기화 | `private final List<String> names = new ArrayList<>();` |
| 메서드 | 자식 클래스가 **재정의(override)** | `public final void close()` |
| 클래스 | 다른 클래스가 **상속** | `public final class String` |

> 한 줄 요약: 변수·필드에 붙으면 «**다시 대입 금지**», 메서드에 붙으면 «**재정의 금지**», 클래스에 붙으면 «**상속 금지**»입니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
값이나 동작이 중간에 바뀌면, 코드를 읽는 사람은 «지금 이 변수에 무엇이 들어 있는지»를 따라가야 합니다. 실수로 바꿔치기한 곳이 있으면 버그가 됩니다.

### 도입 이유
1. **실수를 컴파일러가 막아 줍니다.** 다시 대입하는 코드를 쓰면 실행 전에 컴파일 에러가 납니다.
2. **의도가 코드에 드러납니다.** «이건 처음 정한 뒤로 안 바뀐다»는 걸 읽는 사람이 바로 압니다.
3. **초기화를 강제합니다.** `final` 필드는 초기화하지 않으면 컴파일되지 않습니다. «비어 있는 상태»가 생길 수 없습니다.
4. **스레드 간 가시성을 보장합니다.** 생성자가 끝난 뒤 다른 스레드에서 봐도 `final` 필드의 값은 제대로 보이도록 JMM(자바 메모리 모델)이 보장합니다.

### 미도입 시 리스크
- 필드가 바꿔치기되어 데이터가 사라지거나(예: 기록부 목록을 새 리스트로 교체), 의존성이 다른 객체로 바뀌는 버그가 생길 수 있습니다.

## 3. 내부 동작 (How it works)

### `final` 은 «참조»를 고정할 뿐, «내용»은 고정하지 않습니다

```java
private final List<String> names = new ArrayList<>();

names.add("kim");            // ✅ 목록 «안에» 넣기 — 허용
names = new ArrayList<>();   // ❌ 목록 «자체를» 바꿔치기 — 컴파일 에러
```

기록부에 비유하면, 기록부에 이름을 **적는 것**은 되고, 기록부를 **새 공책으로 바꿔치기**하는 것은 안 됩니다.

내용까지 못 바꾸게 하려면 **불변 객체**를 써야 합니다.

| | 다시 대입 | 내용 변경 |
|---|---|---|
| `final List<String> a = new ArrayList<>()` | ❌ | ✅ |
| `List<String> b = List.of("kim")` | ✅ | ❌ (`UnsupportedOperationException`) |
| `final List<String> c = List.of("kim")` | ❌ | ❌ |

### 필드 초기화 시점
`final` 필드는 아래 둘 중 한 곳에서 **정확히 한 번** 값을 받아야 합니다.

```java
private final List<String> names = new ArrayList<>();  // ① 선언하면서

private final PatientRepository repo;
public ReceptionService(PatientRepository repo) {
    this.repo = repo;                                   // ② 생성자에서
}
```

## 4. 핵심 구성요소/옵션

| 개념 | 설명 |
|---|---|
| 상수 | `static final` 필드. 클래스에 하나뿐이고 바뀌지 않는 값. 이름은 `UPPER_SNAKE_CASE` (`RequestIds` 의 헤더 이름 상수 등) |
| effectively final | `final` 을 안 붙였지만 한 번도 다시 대입하지 않은 지역 변수. 람다·익명 클래스 안에서는 이런 변수만 쓸 수 있음 |
| `final` 메서드 | 재정의 금지. 동작을 자식이 바꾸면 안 될 때 |
| `final` 클래스 | 상속 금지. `String`, `Integer` 같은 불변 클래스 |

## 5. 프로젝트 사용 구간
- 학습 코드: `MemoryPatientRepository` 의 `names` 필드 — 기록부 목록은 바꿔치기되면 안 되므로 `final`.
- 운영 코드: `ApiEnvelopes` 의 `Clock` 필드처럼 **생성자로 주입받은 의존성 필드**는 `private final`.
- 상수: `RequestIds` 등의 헤더 이름 상수는 `static final`.

## 6. 프로젝트 정책 (필수)
- 생성자로 주입받는 의존성 필드는 **항상 `private final`** 입니다. → `spring/core/DependencyInjection.md` 6장
- 처음 정한 뒤 바꿀 일이 없는 필드는 `final` 을 기본으로 붙입니다.
- 파라미터·지역 변수에는 강제하지 않습니다. 메서드가 짧으면 effectively final 로 충분합니다.

## 7. 예시 코드

```java
// 권장: 주입받은 의존성은 final — 나중에 다른 기록부로 바꿔치기 불가
public class ReceptionService {
    private final PatientRepository repo;
    public ReceptionService(PatientRepository repo) { this.repo = repo; }
}

// 비권장: final 없음 — 세터나 실수로 다른 객체가 들어올 수 있음
public class ReceptionService {
    private PatientRepository repo;
    public void setRepo(PatientRepository repo) { this.repo = repo; }
}
```

## 8. 예외/주의사항/보안
- **`final` ≠ 불변.** `final` 컬렉션이라도 내용은 바뀝니다. 외부에 그대로 돌려주면 바깥에서 내용을 바꿀 수 있으니, 필요하면 `List.copyOf(...)` 로 복사해 돌려줍니다.
- `final` 필드는 세터를 만들 수 없습니다. 그래서 «필드 주입·세터 주입»을 쓰면 `final` 을 못 붙입니다. 생성자 주입이 권장되는 이유 중 하나입니다.

## 9. 테스트 포인트
- [ ] `final` 리스트 필드에 `add` 는 된다
- [ ] `final` 필드에 다시 대입하는 코드는 컴파일되지 않는다 (IDE 에서 확인)
- [ ] `List.of(...)` 로 만든 리스트에 `add` 하면 `UnsupportedOperationException` 이 난다

## 10. 트레이드오프/대안
- `final` 을 많이 붙이면 코드가 조금 길어지지만, 읽는 사람이 추적할 경우의 수가 줄어듭니다.
- 내용까지 고정해야 하면 불변 컬렉션(`List.of`, `List.copyOf`)이나 `record` 를 씁니다.

## 11. 참고자료
- Java Language Specification §4.12.4 final Variables  
  https://docs.oracle.com/javase/specs/jls/se17/html/jls-4.html#jls-4.12.4
- Java Language Specification §17.5 final Field Semantics  
  https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.5

## 12. 변경 이력
- 2026-11-06 / 최초 작성 / Study #37
