# ListAndArrayList

## 0. 문서 메타
- 문서명: `List` 와 `ArrayList` — 여러 개를 담는 목록
- 버전: v1
- 작성일: 2026-11-06
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/why/tight/MemoryPatientRepository.java`
- 관련 이슈/PR: #37

## 1. 정의 (What)

- `List` 는 값을 **여러 개, 순서대로 담는 목록**의 **서식(인터페이스)** 입니다.
- `ArrayList` 는 그 서식을 따르는 **실제 목록(구현 클래스)** 입니다.

```java
private final List<String> names = new ArrayList<>();
//            ^^^^^^^^^^^^         ^^^^^^^^^^^^^^^^^
//            타입: 이름(String)을   실제 객체: List 는 인터페이스라
//            여러 개 담는 목록       new 할 수 없어서 구현체로 만듦
```

> 한 줄 요약: `List` ← `ArrayList` 는 `PatientRepository` ← `MemoryPatientRepository` 와 같은 관계입니다.

## 2. 왜 필요한가 (Why)

- 종이 기록부는 환자 이름을 **여러 개** 담아야 합니다. «여러 개를 담는다» → 컬렉션 필드입니다.

## 3. 내부 동작 (How it works)

| 하고 싶은 것 | 메서드 | 기록부에서 |
|---|---|---|
| 목록에 하나 넣기 | `add(값)` | `save` → `names.add(name)` |
| 담긴 개수 | `size()` | `count` → `return names.size()` |

## 4. 핵심 구성요소/옵션
- `List<String>` 의 `<String>` 은 «이 목록에는 `String` 만 담는다» 는 표시(제네릭)입니다.
- `List`, `ArrayList` 는 `java.util` 패키지라 import 가 필요합니다. IntelliJ 에서 `Option + Enter` → Import class.

## 5. 프로젝트 사용 구간
- `MemoryPatientRepository.names`

## 6. 프로젝트 정책 (필수)
- 컬렉션 필드 이름은 복수형으로 짓습니다 (`names`). → `java/oop/MethodSignature.md`
- 필드 타입은 서식(`List`)으로, 객체는 구현(`ArrayList`)으로 만듭니다.

## 7. 예시 코드
- 1장, 3장 예시

## 8. 예외/주의사항/보안
- 제네릭에는 기본형을 쓸 수 없습니다 (`List<int>` ✗, `List<Integer>` ✓). → `java/type/PrimitiveAndWrapper.md`

## 9. 테스트 포인트
- [ ] `add` 로 넣은 개수만큼 `size()` 가 늘어난다

## 10. 트레이드오프/대안
- 해당 없음

## 11. 참고자료
- The Java Tutorials — The List Interface  
  https://docs.oracle.com/javase/tutorial/collections/interfaces/list.html

## 12. 변경 이력
- 2026-11-06 / 최초 작성 / Study #37
