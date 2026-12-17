# MethodSignature

## 0. 문서 메타
- 문서명: 메서드 선언 — 받는 것(파라미터)과 돌려주는 것(반환 타입), 이름 짓기
- 버전: v1
- 작성일: 2026-11-06
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/why/tight/`
- 관련 이슈/PR: #37

## 1. 정의 (What)

메서드 선언은 «**무엇을 받아서**, **무엇을 돌려주는가**»를 정하는 한 줄입니다.

```text
반환 타입   메서드이름( 파라미터 타입  파라미터 이름 );
   ▲                         ▲
 출력(대답)                  입력(재료)
```

- **파라미터**: 메서드를 부르는 쪽이 **넘겨주는 값**이 들어오는 자리입니다.
- **반환 타입**: 메서드가 끝나고 부른 쪽에 **돌려주는 값**의 타입입니다. 돌려줄 게 없으면 `void` 입니다.
- **시그니처**: 메서드 이름 + 파라미터 타입 목록. 같은 클래스에서 시그니처가 같은 메서드는 둘일 수 없습니다(반환 타입은 시그니처에 포함되지 않음).

> 한 줄 요약: «건네줘야 하는 것»은 괄호 안, «대답으로 받는 것»은 맨 앞입니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
요구사항 문장을 코드로 옮길 때, 입력과 출력을 헷갈리면 엉뚱한 선언이 나옵니다.

```java
void count(Integer count);   // ✗ «숫자를 받는다» — 원하는 건 «숫자를 알려 준다»
int count();                 // ✓ «아무것도 안 받고 숫자로 대답한다»
```

### 도입 이유
선언 한 줄만 봐도 «이 메서드에 무엇을 줘야 하고, 무엇이 돌아오는지»가 보여야 쓰는 사람이 내부를 열어 보지 않아도 됩니다.

## 3. 내부 동작 (How it works) — 문장을 선언으로 번역하기

| 문장 | 받는 것 | 돌려주는 것 | 선언 |
|---|---|---|---|
| «환자를 저장한다» | 저장할 이름 | 없음 | `void save(String name)` |
| «저장된 환자 수를 알려 준다» | 없음 | 숫자 | `int count()` |
| «환자를 등록한다» | 등록할 이름 | 없음 | `void register(String name)` |

말을 건다고 생각하면 구분이 쉽습니다.
- «kim 저장해 줘» → 이름을 **건네야** 하고, 대답은 없음
- «지금 몇 명이야?» → 건넬 건 없고, 숫자로 **대답**을 받음

### 값이 흘러가는 길

```text
테스트           reception.register("kim")
                         │ "kim" 을 넘김
ReceptionService   register(String name) { repo.save(name); }
                                                  │ 받은 name 을 그대로 넘김
MemoryPatientRepository  save(String name) { names.add(name); }
```

### 메서드를 떠올리는 다섯 가지 질문

| # | 질문 | `register` 에 적용 | 코드 |
|---|---|---|---|
| 1 | 무슨 일을 하나? (동사) | 환자를 등록한다 | 이름: `register` |
| 2 | 이 일을 하려면 바깥에서 무엇을 받아야 하나? | 누구를 등록할지는 접수처가 모름 → 환자 이름 | 파라미터: `(String name)` |
| 3 | 끝나고 돌려줄 게 있나? | 등록만 하면 끝 | 반환: `void` |
| 4 | 이 일을 하려면 미리 갖고 있어야 하는 게 있나? | 적을 기록부 | 필드: `repository` |
| 5 | 실제로 누가 처리하나? | 저장은 기록부에 맡긴다 | 본문: `repository.save(name);` |

2번과 4번의 구분 기준입니다.
- **매번 달라지는 것**(이번 환자 이름) → **파라미터**
- **항상 필요한 것**(기록부) → **필드**

### 쓰는 쪽에서 먼저 상상하기

메서드를 만들기 전에 «쓰는 쪽이 어떻게 부르고 싶은가»를 한 줄로 먼저 씁니다.

```java
reception.register("kim");            // "kim" 하나를 넘김 → (String name), 결과를 안 받음 → void
int count = clinic.patientCount();    // 괄호가 비어 있음 → (), 결과를 int 로 받음 → int
```

테스트를 먼저 쓰면(TDD) 이 한 줄이 테스트 안에 생기고, 아직 없는 메서드는 빨간 줄(컴파일 에러)로 표시됩니다. 그 빨간 줄이 «만들 메서드 목록»입니다.

## 4. 핵심 구성요소/옵션 — 이름 짓기

### 단수와 복수
| 담기는 것 | 이름 |
|---|---|
| 하나 | `name` |
| 여러 개 (컬렉션) | `names` |

`names.add(name)` 처럼 나눠 두면 «목록에 이름 하나를 넣는다»로 문장처럼 읽힙니다.

### 필드와 파라미터 이름이 같으면: 가려짐(shadowing)

```java
private final List<String> name = new ArrayList<>();   // 필드 name

public void save(String name) {                        // 파라미터 name
    name.add(name);   // ✗ 메서드 안에서는 파라미터가 필드를 가림 → String 에 add 가 없어 컴파일 에러
}
```

메서드 안에서 같은 이름이 있으면 **가장 가까운 것(파라미터·지역 변수)** 이 이깁니다. 필드를 가리키려면 `this.name` 이라고 써야 합니다.
생성자에서 `this.repo = repo;` 라고 쓰는 것도 같은 이유입니다 — 왼쪽은 필드, 오른쪽은 파라미터입니다.

## 5. 프로젝트 사용 구간
- `PatientRepository`, `ReceptionService`, `ClinicService` 의 메서드 선언

## 6. 프로젝트 정책 (필수)
- 컬렉션 필드는 복수형으로 짓습니다 (`names`, `patients`).
- 필드와 파라미터를 의도적으로 같은 이름으로 쓰는 곳은 생성자·세터뿐이며, 그때는 `this.` 를 붙입니다.

## 7. 예시 코드

```java
public interface PatientRepository {
    void save(String name);   // 받는 것: 이름 / 돌려주는 것: 없음
    int count();              // 받는 것: 없음 / 돌려주는 것: 숫자
}
```

## 8. 예외/주의사항/보안
- 반환 타입이 `void` 가 아닌데 `return` 이 없으면 컴파일 에러입니다.
- IDE 가 자동으로 만든 구현의 `return 0;` 은 임시값입니다. 그대로 두면 항상 0 이 나옵니다.

## 9. 테스트 포인트
- [ ] `save` 로 이름을 넘기면 `count` 가 1 늘어난다
- [ ] 필드와 파라미터 이름이 같을 때 `this.` 없이 쓰면 파라미터를 가리킨다

## 10. 트레이드오프/대안
- 파라미터가 많아지면(4~5개 이상) 객체로 묶는 것을 고려합니다(`Patient` 같은 도메인 객체, 요청 DTO).

## 11. 참고자료
- The Java Tutorials — Defining Methods  
  https://docs.oracle.com/javase/tutorial/java/javaOO/methods.html
- Java Language Specification §6.4.1 Shadowing  
  https://docs.oracle.com/javase/specs/jls/se17/html/jls-6.html#jls-6.4.1

## 12. 변경 이력
- 2026-11-06 / 최초 작성 / Study #37
- 2026-11-11 / 메서드를 떠올리는 다섯 가지 질문, 쓰는 쪽에서 먼저 상상하기 추가 / Study #37
