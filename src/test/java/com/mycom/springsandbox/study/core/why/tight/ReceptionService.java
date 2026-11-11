package com.mycom.springsandbox.study.core.why.tight;

/**
 * ③ 접수처 — A단계: 강한 결합
 *
 * 문장: 접수처는 일하려면 «종이 기록부가 필요하다». 그 기록부는 접수처가 «직접 만든다».
 *       접수처는 «환자를 등록한다». 등록하면 기록부에 저장한다.
 */
public class ReceptionService {
    // TODO «종이 기록부가 필요하다» + «직접 만든다» → 필드 + new
    //      (A단계라서 타입은 일부러 인터페이스가 아니라 구현 클래스로)
    private final MemoryPatientRepository repository = new MemoryPatientRepository();

    // TODO «환자를 등록한다» → 메서드. 받은 이름을 기록부에 저장
    public void register(String name){
        repository.save(name);
    }
}
