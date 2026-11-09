# Static

## 0. 문서 메타
- 문서명: `static` 키워드 — 객체가 아니라 클래스에 하나
- 버전: v1
- 작성일: 2026-11-09
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/why/tight/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

`static` 은 «**객체마다가 아니라 클래스에 하나만** 있다»는 뜻입니다. 그래서 `new` 없이 **클래스 이름으로 바로** 찾아갈 수 있습니다.

«정적»은 «값이 고정»이라는 뜻이 아닙니다. 객체처럼 `new` 로 그때그때 생기는 게 아니라 **처음부터 정해진 자리에 하나** 있다는 뜻입니다.

| 키워드 | 뜻 | 값을 바꿀 수 있나 |
|---|---|---|
| `static` | 클래스에 **하나뿐** | 바꿀 수 있음 |
| `final` | **다시 대입 금지** | 못 바꿈 |
| `static final` | 하나뿐 + 다시 대입 금지 = **상수** | 못 바꿈 |

## 2. 왜 필요한가 (Why) — 일반 필드는 왜 `new` 없이 못 쓰나

«하나뿐»인 것은 **클래스**이지 **객체**가 아닙니다. 일반 필드는 객체마다 생기는 칸이라, 몇 개가 생길지는 `new` 횟수에 달려 있습니다.

| `new MemoryPatientRepository()` 횟수 | `names` 공간 |
|---|---|
| 0번 | **0개** (어디에도 없음) |
| 1번 | 1개 |
| 2번 (A단계: 접수처 + 진료실) | **2개, 서로 별개** |

자바는 객체가 몇 개 만들어질지 미리 알 수 없으므로, 일반 필드·메서드는 **객체 없이 쓸 수 없게** 문법으로 막혀 있습니다.

```java
MemoryPatientRepository.save("kim");
// 컴파일 에러: Non-static method 'save(String)' cannot be referenced from a static context
```

일반 메서드 `save` 는 «**어느 객체의** `names` 에 넣을지»(`this`)가 있어야 실행됩니다.

## 3. 내부 동작 (How it works) — `static` 필드가 만들어지는 과정

`static` 필드는 `new` 가 아니라 **클래스가 처음 쓰일 때 JVM 이 한 번** 만듭니다(클래스 로딩).

1. **로딩**: `.class` 를 읽어 클래스 정보를 올림
2. **준비**: `static` 필드 칸을 만들고 기본값(`null`, `0`)으로 채움
3. **초기화**: `static` 필드 초기값과 `static { }` 블록을 위에서부터 **한 번** 실행

이후에는 다시 만들지 않고 프로그램이 끝날 때까지 그 하나를 씁니다. → `java/jvm/Jvm.md`

## 4. 핵심 구성요소/옵션

| | `static` 필드 | 일반 필드 (`names`) |
|---|---|---|
| 누구 것 | **클래스** | **객체** |
| 개수 | 클래스당 **1개** | `new` 횟수만큼 |
| 생성 시점 | 클래스가 처음 쓰일 때 1번 (JVM) | `new` 할 때마다 (내 코드) |
| 접근 | `클래스.필드` | `변수.필드` |
| 수명 | 거의 프로그램 끝까지 | 가리키는 변수가 없어지면 GC |
| 메서드에서 `this` | 없음 | 있음 |
| 다른 구현으로 갈아 끼우기 | **불가** | 가능 |

메서드 **코드**는 `static` 이든 아니든 메서드 영역에 하나만 있습니다. 차이는 필드 **값** 공간이 어디 생기느냐입니다. → `java/jvm/MemoryArea.md`

## 5. 프로젝트 사용 구간
- 상수: `static final` (헤더 이름 등)

## 6. 프로젝트 정책 (필수)
- 공유가 필요한 협력 객체(기록부 등)를 `static` 으로 만들지 않습니다. 하나를 공유해야 하면 **객체 하나를 만들어 주입**합니다(Spring 싱글톤 빈).

## 7. 예시 코드

```java
public class MemoryPatientRepository {
    private static final List<String> NAMES = new ArrayList<>();   // 비권장
    public static void save(String name) { NAMES.add(name); }
}
MemoryPatientRepository.save("kim");   // new 없이 바로 쓸 수는 있다
```

- 공유는 되지만, 프로그램 전체에 기록부가 **하나로 고정**되어 가짜·DB 구현으로 **바꿔 끼울 수 없고**, 테스트끼리 같은 목록을 공유합니다.
- `Coupling.md` 의 «결합도가 높다는 신호» 세 번째(`static` 으로 직접 꺼내 씀)입니다.

## 8. 예외/주의사항/보안
- `static` 이어도 내용은 바뀝니다 (`static List` 에 `add` 가능). 값 고정은 `final` 의 역할입니다.
- **`static` vs Spring 싱글톤 빈**: 둘 다 «하나를 공유»하지만, `static` 은 클래스에 고정되어 교체가 안 되고, 싱글톤 빈은 일반 객체 하나를 주입하므로 교체가 됩니다. (후속 Study: 7. 스코프)

## 9. 테스트 포인트
- [ ] `static` 필드는 객체를 여러 번 `new` 해도 하나를 공유한다
- [ ] 일반 필드는 `new` 할 때마다 따로 생긴다

## 10. 트레이드오프/대안
- 상태 없는 유틸 메서드(`Math.max`)나 상수에는 `static` 이 적합합니다.
- 상태를 가진 공유 객체는 `static` 대신 주입으로 공유합니다.

## 11. 참고자료
- The Java Tutorials — Understanding Class Members  
  https://docs.oracle.com/javase/tutorial/java/javaOO/classvars.html

## 12. 변경 이력
- 2026-11-09 / 최초 작성 / Study #37
