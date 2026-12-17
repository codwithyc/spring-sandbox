package com.mycom.springsandbox.study.core.why.manual;

import com.mycom.springsandbox.study.core.why.tight.PatientRepository;

/**
 * ② 진료실 — B단계: 받아서 쓴다 (수동 DI)
 *
 * 문장: 진료실도 «기록부가 필요하다». 그 기록부는 «바깥에서 받는다».
 *       진료실은 «등록된 환자 수를 알려 준다».
 */
public class ClinicService {
    // TODO 접수처와 똑같이 → 인터페이스 타입 필드 + 생성자로 받기
    private final PatientRepository patientRepository;

    public ClinicService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // TODO «등록된 환자 수를 알려 준다» → A단계와 같은 메서드
    public int patientCount(){
        return patientRepository.count();
    }
}
