# PrimitiveAndWrapper

## 0. 문서 메타
- 문서명: 기본형(`int`)과 래퍼 클래스(`Integer`)
- 버전: v1
- 작성일: 2026-11-06
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/why/tight/PatientRepository.java`
- 관련 이슈/PR: #37

## 1. 정의 (What)

자바의 값은 **기본형(primitive type)** 과 **참조형(reference type)** 으로 나뉩니다.
**래퍼 클래스(wrapper class)** 는 기본형 값을 **객체로 감싼** 참조형입니다.

| 기본형 | 래퍼 클래스 |
|---|---|
| `int` | `Integer` |
| `long` | `Long` |
| `double` | `Double` |
| `boolean` | `Boolean` |
| `char` | `Character` |
| `byte` · `short` · `float` | `Byte` · `Short` · `Float` |

| | `int` (기본형) | `Integer` (래퍼) |
|---|---|---|
| 정체 | 숫자 값 그 자체 | `int` 를 감싼 **객체** |
| `null` | 불가 (필드 기본값 `0`) | 가능 (필드 기본값 `null`) |
| 제네릭·컬렉션 | 못 씀 (`List<int>` ✗) | 씀 (`List<Integer>`) |
| 값 비교 | `==` | `equals()` |

> 한 줄 요약: **기본은 `int`**, «값이 없을 수 있다» 또는 «객체가 필요하다»일 때만 `Integer` 입니다.

## 2. 왜 필요한가 (Why)

### 해결하려는 문제
- 기본형은 빠르고 가볍지만 객체가 아니라서 컬렉션·제네릭에 넣을 수 없고, «값이 없음(`null`)»을 표현할 수 없습니다.

### 도입 이유 (래퍼를 쓰는 상황)
1. **컬렉션·제네릭**: `List<Integer>`, `Map<String, Long>`, `Optional<Integer>`
2. **값이 없을 수 있을 때**
   - DB 의 비어 있을 수 있는 컬럼 (입력 안 한 나이)
   - 선택 요청 파라미터: `@RequestParam(required = false) Integer page` → 안 보내면 `null`
   - JPA 엔티티 ID: `Long id` → 저장 전 `null`, 저장 후 값
3. **`0` 과 «없음» 을 구분해야 할 때**: «0점» 과 «아직 채점 안 함» 은 다른 상태

### 미도입 시 리스크
- 기본형으로 «없음» 을 표현하려고 `0` 이나 `-1` 같은 특수값을 쓰면, 진짜 0 과 구분되지 않는 버그가 생깁니다.

## 3. 내부 동작 (How it works)

### 오토박싱 · 언박싱
자바는 기본형과 래퍼 사이를 자동으로 바꿔 줍니다.

```java
Integer a = 10;     // 오토박싱: Integer.valueOf(10)
int b = a;          // 언박싱:   a.intValue()
```

### 함정 ① 언박싱 중 `NullPointerException`

```java
Integer age = null;
int x = age;        // age.intValue() 를 호출하다 NullPointerException
```

### 함정 ② `==` 비교

```java
Integer a = 127, b = 127;
a == b;             // true  — -128 ~ 127 은 캐시된 같은 객체를 씀
Integer c = 1000, d = 1000;
c == d;             // false — 서로 다른 객체(주소 비교)
c.equals(d);        // true  — 값 비교
```

캐시 범위 안에서는 우연히 `true` 가 나와서 버그를 늦게 발견하게 됩니다. 래퍼 값 비교는 항상 `equals()` 를 씁니다.

## 4. 핵심 구성요소/옵션

| 메서드 | 용도 |
|---|---|
| `Integer.valueOf(int)` | 박싱 (캐시 사용) |
| `Integer.parseInt(String)` | 문자열 → `int` |
| `intValue()` | 언박싱 |
| `Integer.compare(a, b)` | 크기 비교 |

## 5. 프로젝트 사용 구간
- `PatientRepository.count()` 는 `int` — 환자 수는 «없음» 이 아니라 최소 `0` 이므로.
- 나중에 JPA 엔티티 ID 는 `Long` — 저장 전 `null` 상태가 필요하므로.

## 6. 프로젝트 정책 (필수)
- 기본은 기본형을 씁니다.
- `null` 이 의미 있는 상태(없음·미입력·저장 전)일 때만 래퍼를 씁니다.
- 래퍼끼리 값 비교는 `equals()` 또는 `Objects.equals()` 로 합니다.

## 7. 예시 코드

```java
int count();                                   // 권장: 개수는 항상 0 이상
Integer count();                               // 비권장: null 이 나올 이유가 없음

@RequestParam(required = false) Integer page   // 권장: 안 보낸 경우를 null 로 구분
```

## 8. 예외/주의사항/보안
- 래퍼를 반환하는 메서드의 결과를 기본형 변수에 바로 받으면 `null` 일 때 NPE 가 납니다.
- 반복문 안에서 래퍼로 계산하면 박싱·언박싱이 반복되어 느려질 수 있습니다.

## 9. 테스트 포인트
- [ ] `Integer` 가 `null` 일 때 `int` 로 받으면 `NullPointerException`
- [ ] `Integer` 127 끼리는 `==` 가 true, 1000 끼리는 false, `equals` 는 둘 다 true

## 10. 트레이드오프/대안
- 기본형: 빠르고 메모리 적음, `null` 불가
- 래퍼: `null`·컬렉션 가능, 박싱 비용과 NPE 위험
- 대안: «없음» 을 `Optional` 이나 `OptionalInt` 로 표현

## 11. 참고자료
- The Java Tutorials — Autoboxing and Unboxing  
  https://docs.oracle.com/javase/tutorial/java/data/autoboxing.html
- Java Language Specification §5.1.7 Boxing Conversion  
  https://docs.oracle.com/javase/specs/jls/se17/html/jls-5.html#jls-5.1.7

## 12. 변경 이력
- 2026-11-06 / 최초 작성 / Study #37
