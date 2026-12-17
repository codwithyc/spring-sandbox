package com.mycom.springsandbox.study.core.why.manual;

import com.mycom.springsandbox.study.core.why.tight.PatientRepository;

/**
 * ① 접수처 — B단계: 받아서 쓴다 (수동 DI)
 *
 * 문장: 접수처는 일하려면 «기록부가 필요하다». 그 기록부는 접수처가 만들지 않고 «바깥에서 받는다».
 *       접수처는 «환자를 등록한다». 등록하면 받은 기록부에 저장한다.
 *
 * A단계(tight)와 비교: 필드 줄에서 new 가 사라지고, 생성자가 생긴다.
 * 기록부(PatientRepository·MemoryPatientRepository)는 tight 패키지 것을 그대로 쓴다.
 */
public class ReceptionService {
    // TODO «기록부가 필요하다» → 필드. 타입은 이번엔 구현 클래스가 아니라 인터페이스(PatientRepository)
    //      new 는 쓰지 않는다
    private final PatientRepository patientRepository;

    // TODO «바깥에서 받는다» → 생성자. 받은 기록부를 필드에 넣는다
    public ReceptionService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // TODO «환자를 등록한다» → A단계와 같은 메서드
    public void register(String name){
        patientRepository.save(name);
    }
}
