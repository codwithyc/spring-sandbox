package com.mycom.springsandbox.study.core.why.tight;

/**
 * ① 환자 기록부 (약속)
 *
 * 문장: 환자 기록부는 «환자를 저장»할 수 있고, «저장된 환자 수를 알려 줄» 수 있어야 한다는 약속이다.
 *
 * 환자는 클래스로 만들지 않고 «이름(String)» 하나로 표현한다.
 * 저장할 이름은 부르는 쪽(접수처)이 파라미터로 넘겨준다.
 */
public interface PatientRepository {
    // TODO 동사 «환자를 저장한다» → 돌려줄 값이 없는 메서드 (본문 없이 선언만)
    void save(String name);

    // TODO «저장된 환자 수를 알려 준다» → 숫자를 돌려주는 메서드 (본문 없이 선언만)
    int count();
}
