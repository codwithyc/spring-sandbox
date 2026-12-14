package com.mycom.springsandbox.study.core.why.manual;

import com.mycom.springsandbox.study.core.why.tight.MemoryPatientRepository;
import com.mycom.springsandbox.study.core.why.tight.PatientRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ③ B단계 질문을 테스트로
 *
 * 질문: 기록부를 하나만 만들어서 접수처와 진료실에 «같은 것» 을 넘겨주면,
 *       접수처에서 등록한 환자가 진료실에서도 보일까?
 *
 * 누가 new 를 하나? → 서비스가 아니라 «테스트(조립하는 쪽)» 가 한다.
 * 실행 전에 노션 «2.6 예상한 동작» 에 예상과 이유를 먼저 적는다.
 */
class ManualDiTest {

    @Test
    @DisplayName("기록부를 한 번만 만들어 접수처와 진료실에 같이 넘기면, 접수처에서 등록한 환자를 진료실에서도 볼 수 있을까")
    void sharedRepository() {
        // given — 기록부는 여기서 «한 번» new, 그 주소를 두 서비스에 넘긴다
        PatientRepository repository = new MemoryPatientRepository();
        ReceptionService reception = new ReceptionService(repository);
        ClinicService clinicService = new ClinicService(repository);
        System.out.println("넘긴 기록부 = " + repository);

        // when — 접수처에서 kim 을 등록한다
        reception.register("kim");

        // then — 진료실도 같은 기록부를 보므로 1명
        Assertions.assertThat(clinicService.patientCount())
                .as("접수처와 진료실이 같은 기록부 하나를 받았으므로 kim 이 진료실에서도 보인다")
                .isEqualTo(1);
    }
}
