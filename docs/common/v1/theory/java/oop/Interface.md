# Interface

## 0. 문서 메타
- 문서명: 인터페이스 — 구현과 분리된 약속
- 버전: v1
- 작성일: 2026-11-05
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

**인터페이스(Interface)** 는 «이런 기능을 제공한다»는 **약속(메서드 시그니처)** 만 정의한 타입입니다.
실제 동작은 인터페이스를 `implements` 한 **구현 클래스**가 채웁니다.

```java
public interface MemberRepository {          // 약속
    void save(Member member);
}

public class MemoryMemberRepository implements MemberRepository {  // 구현
    public void save(Member member) { /* 메모리에 저장 */ }
}
```

> 한 줄 요약: 인터페이스는 **«무엇을 할 수 있는가»**, 구현 클래스는 **«어떻게 하는가»** 입니다.

비유하면 인터페이스는 커피머신의 **«물 들어오는 구멍» 규격**입니다.
규격만 맞으면 정수기(`MemoryMemberRepository`)를 꽂든 생수통(`JdbcMemberRepository`)을 꽂든 커피머신은 상관하지 않습니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
사용하는 쪽이 구현 클래스를 직접 알면, 구현을 교체할 때 사용하는 쪽까지 고쳐야 합니다.

### 도입 이유
- 사용하는 쪽은 **인터페이스 타입만** 알면 됩니다. 구현이 바뀌어도 코드가 그대로입니다.
- 하나의 약속에 여러 구현(메모리·DB·테스트용 가짜)을 만들어 갈아 끼울 수 있습니다(**다형성**).
- 결합도를 낮추는 출발점이며, DIP 의 «추상»이 바로 인터페이스입니다. → `DependencyInversionPrinciple.md`

### 미도입 시 리스크
- 구현 교체, 테스트용 가짜 주입이 모두 어려워집니다.

## 3. 내부 동작 (How it works)

### `implements` — «서식을 따른다»
`implements` 는 «이 클래스는 저 인터페이스가 정한 메서드를 전부 만들어 두겠다» 는 선언입니다.
병원에 비유하면, 인터페이스(`PatientRepository`)는 병원이 정한 **환자 기록부 서식**이고, `implements` 는 종이 기록부 표지에 «이 기록부는 그 서식을 따릅니다» 라고 적는 것입니다.

```java
public class MemoryPatientRepository implements PatientRepository { ... }
```

1. **컴파일러가 서식을 검사합니다.** 서식의 칸(`save`, `count`)을 하나라도 안 만들면 `must implement abstract method` 컴파일 에러가 납니다. 빨간 줄이 사라지면 서식을 다 따른 것입니다.
2. **서식 타입 자리에 넣을 수 있습니다.** `PatientRepository repo = new MemoryPatientRepository();`
3. 구현한 메서드에는 `@Override` 를 붙여 «서식의 칸을 채웠다» 를 컴파일러에게 확인받습니다. → `Override.md`

자바 표준 라이브러리도 같은 구조입니다. `List`(서식) ← `ArrayList`(구현). 그래서 `List<String> names = new ArrayList<>();` 처럼 씁니다.

### 동적 바인딩

```java
MemberRepository repo = new MemoryMemberRepository();
repo.save(member);
```

- 변수 타입(`MemberRepository`)은 «무엇을 호출할 수 있는지»를 정합니다. 컴파일러는 이 타입 기준으로 검사합니다.
- 실제로 실행되는 메서드는 **객체의 실제 클래스**(`MemoryMemberRepository`)의 것입니다. 실행 시점에 결정되며, 이를 **동적 바인딩**이라고 합니다.
- 그래서 같은 `repo.save(...)` 코드가 꽂힌 구현에 따라 다르게 동작합니다.

## 4. 핵심 구성요소/옵션

| 구성요소 | 의미 |
|---|---|
| 추상 메서드 | 시그니처만 있고 본문이 없음. 구현 클래스가 반드시 구현 |
| `default` 메서드 (Java 8+) | 인터페이스에 기본 구현을 둠. 구현 클래스가 재정의 가능 |
| `static` 메서드 | 인터페이스에 속한 유틸 메서드 |
| 상수 | 인터페이스 필드는 자동으로 `public static final` |
| 다중 구현 | 클래스 하나가 여러 인터페이스를 `implements` 가능 |

## 5. 프로젝트 사용 구간
- 저장소, 외부 연동 클라이언트처럼 **구현이 바뀔 수 있는 협력 객체**는 인터페이스로 정의하고, 사용하는 쪽은 인터페이스 타입으로 주입받습니다.
- Spring 은 주입할 때 **타입(인터페이스)** 으로 빈을 찾습니다. 그 인터페이스의 구현 빈이 하나면 그것을 넣어 줍니다. → `spring/core/DependencyInjection.md`

## 6. 프로젝트 정책 (필수)
- 협력 객체의 필드·생성자 파라미터 타입은 가능하면 인터페이스로 둡니다.
- 구현이 하나뿐이고 바뀔 계획도 없는 클래스에 인터페이스를 미리 만들지는 않습니다. 교체 필요가 생길 때 추출합니다.

## 7. 예시 코드

```java
// 권장: 인터페이스 타입으로 받음 → 무엇이든 꽂을 수 있음
private final MemberRepository repo;

// 비권장: 구현 타입으로 받음 → 이 구현에 묶임
private final MemoryMemberRepository repo;
```

## 8. 예외/주의사항/보안
- 인터페이스는 직접 `new` 할 수 없습니다(구현이 없으므로).
- 인터페이스의 **메서드 시그니처를 바꾸면** 모든 구현과 사용하는 쪽이 함께 바뀝니다. 인터페이스로 막을 수 있는 건 «구현 교체»까지입니다.
- 같은 인터페이스의 구현 빈이 둘 이상이면 Spring 은 어느 것을 넣을지 몰라 에러를 냅니다 → `@Primary`, `@Qualifier` (후속 Study)

## 9. 테스트 포인트
- [ ] 인터페이스 타입 변수에 서로 다른 구현을 넣으면 같은 호출이 다르게 동작한다
- [ ] 인터페이스 타입으로 받는 서비스는 테스트에서 가짜 구현을 넣어 검증할 수 있다

## 10. 트레이드오프/대안
- 장점: 교체 가능성, 테스트 용이, 결합도 감소
- 단점: 파일이 늘고, 코드를 따라갈 때 «실제로 어떤 구현이 실행되는지» 한 단계 더 찾아야 합니다.
- 대안: 추상 클래스 — 공통 상태나 구현 일부를 공유해야 할 때. 단, 다중 상속은 불가합니다.

## 11. 참고자료
- The Java Tutorials — Interfaces  
  https://docs.oracle.com/javase/tutorial/java/IandI/createinterface.html

## 12. 변경 이력
- 2026-11-05 / 최초 작성 / Study #37
- 2026-11-06 / `implements` «서식» 설명 추가 / Study #37
