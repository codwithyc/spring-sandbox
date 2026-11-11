package com.mycom.springsandbox.study.core.why.tight;


import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ⑤ A단계 질문을 테스트로
 *
 * 질문: 접수처와 진료실이 각자 안에서 기록부를 직접 new 하면,
 *       접수처에서 등록한 환자가 진료실에서도 보일까?
 *
 * 실행 전에 노션 «8.1 예상한 동작» 에 예상과 이유를 먼저 적는다.
 */
class TightCouplingTest {
    // TODO «질문» → @Test 메서드 + @DisplayName 에 질문 문장

    @Test
    @DisplayName("접수처와 진료실이 각자 기록부를 new 하면, 접수처에서 등록한 환자를 진료실에서도 볼 수 있을까")
    void separateRepositories(){
        //   given : 접수처와 진료실을 만든다
        ReceptionService reception = new ReceptionService();
        ClinicService clinicService = new ClinicService();

        //   when  : 접수처에서 "kim" 을 등록한다
        reception.register("kim");

        //   then  : 진료실의 환자 수가 1 일 것이라고 예상한다 → assertThat(...).isEqualTo(1)
        Assertions.assertThat(clinicService .patientCount())
                .as("접수처와 진료실이 각자 new 해서 기록부가 두 개 — kim 은 접수처 기록부에만 있다")
                .isEqualTo(1);
    }

    /*
     * 왜 기록부가 두 개 생기나 — 서비스 안의 필드 줄과 «같은 코드» 를 테스트에서 직접 실행해 확인한다.
     *   ReceptionService: private final MemoryPatientRepository repository = new MemoryPatientRepository();
     *   ClinicService   : private final MemoryPatientRepository repository = new MemoryPatientRepository();
     * 객체를 println 하면 «클래스이름@번호» 가 찍힌다. 번호가 다르면 다른 객체다.
     */
    @Test
    @DisplayName("new 를 두 번 하면 기록부 객체가 두 개 생기고, 한쪽에 저장해도 다른 쪽은 비어 있다")
    void twoNewsMakeTwoRepositories() {
        // given — 접수처 필드 줄, 진료실 필드 줄과 같은 new 를 두 번
        MemoryPatientRepository receptionRepository = new MemoryPatientRepository();
        MemoryPatientRepository clinicRepository = new MemoryPatientRepository();
        System.out.println("접수처 기록부 = " + receptionRepository);
        System.out.println("진료실 기록부 = " + clinicRepository);

        // when — 접수처 기록부에만 저장
        receptionRepository.save("kim");

        // then — 서로 다른 객체이고, 진료실 기록부는 비어 있다
        Assertions.assertThat(receptionRepository).isNotSameAs(clinicRepository);
        Assertions.assertThat(receptionRepository.count()).isEqualTo(1);
        Assertions.assertThat(clinicRepository.count()).isZero();
    }
}
