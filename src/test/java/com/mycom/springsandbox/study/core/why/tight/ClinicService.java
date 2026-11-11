package com.mycom.springsandbox.study.core.why.tight;

/**
 * ④ 진료실 — A단계: 강한 결합
 *
 * 문장: 진료실도 일하려면 «종이 기록부가 필요하다». 그 기록부는 진료실이 «직접 만든다».
 *       진료실은 «등록된 환자 수를 알려 준다».
 */
public class ClinicService {
    // TODO 접수처와 똑같이 → 필드 + new
    private final MemoryPatientRepository repository = new MemoryPatientRepository();

    // TODO «등록된 환자 수를 알려 준다» → 숫자를 돌려주는 메서드
    public int patientCount(){
        return repository.count();
    }
}
