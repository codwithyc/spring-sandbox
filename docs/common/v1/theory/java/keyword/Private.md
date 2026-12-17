# Private

## 0. 문서 메타
- 문서명: `private` 접근 제어자
- 버전: v1
- 작성일: 2026-11-06
- 작성자: codwithyc
- 관련 코드 경로: `src/test/java/com/mycom/springsandbox/study/core/why/tight/MemoryPatientRepository.java`
- 관련 이슈/PR: #37

## 1. 정의 (What)

`private` 은 «**이 클래스 안에서만** 접근할 수 있다»는 뜻의 접근 제어자입니다.

```java
private final List<String> names = new ArrayList<>();
```

`names` 는 `MemoryPatientRepository` 안의 메서드(`save`, `count`)에서만 쓸 수 있고, 바깥 클래스에서는 `repo.names` 처럼 직접 꺼낼 수 없습니다.

> 한 줄 요약: 바깥에서 기록부 **속을 마음대로 건드리지 못하게** 막는 표시입니다.

## 2. 왜 필요한가 (Why)

- 기록부의 환자 목록(`names`)을 바깥에서 직접 건드릴 수 있으면, `save` 를 거치지 않고 목록을 바꾸거나 비울 수 있습니다.
- `private` 으로 막아 두면 목록은 **약속한 메서드(`save`, `count`)로만** 다루게 됩니다.

## 3. 내부 동작 (How it works)

```java
// 같은 클래스 안 — 됨
public void save(String name) {
    names.add(name);
}

// 바깥 클래스 — 컴파일 에러
MemoryPatientRepository repo = new MemoryPatientRepository();
repo.names.add("kim");   // ✗ names has private access
```

접근 가능 여부는 **컴파일할 때** 검사합니다.

## 4. 핵심 구성요소/옵션
- 필드 선언 앞에 붙입니다: `private` + (`final`) + 타입 + 이름

## 5. 프로젝트 사용 구간
- `MemoryPatientRepository.names`

## 6. 프로젝트 정책 (필수)
- 필드는 `private` 으로 둡니다.

## 7. 예시 코드
- 3장 예시

## 8. 예외/주의사항/보안
- `private` 은 «바깥에서 접근 금지», `final` 은 «다시 대입 금지» 로 서로 다른 것을 막습니다. 둘을 함께 써서 «바깥에서 못 건드리고, 안에서도 바꿔치기 못 하는» 필드로 만듭니다. → `Final.md`

## 9. 테스트 포인트
- 해당 없음

## 10. 트레이드오프/대안
- 해당 없음

## 11. 참고자료
- The Java Tutorials — Controlling Access to Members of a Class  
  https://docs.oracle.com/javase/tutorial/java/javaOO/accesscontrol.html

## 12. 변경 이력
- 2026-11-06 / 최초 작성 / Study #37
