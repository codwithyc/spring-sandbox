package com.mycom.springsandbox.study.core.why.container;

import com.mycom.springsandbox.study.core.why.manual.ClinicService;
import com.mycom.springsandbox.study.core.why.manual.ReceptionService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * ② C단계 질문을 테스트로
 *
 * 질문: 접수처·진료실을 내가 new 하지 않고 Spring 컨테이너에서 꺼내 쓰면,
 *       접수처에서 등록한 환자가 진료실에서도 보일까?
 *
 * 누가 new 를 하나? → 테스트도 아니고 «컨테이너» 가 AppConfig 를 보고 한다.
 * 실행 전에 노션 «2.7 예상한 동작» 에 예상과 이유를 먼저 적는다.
 */
class ContainerDiTest {

    @Test
    @DisplayName("접수처와 진료실을 Spring 컨테이너에서 꺼내 쓰면, 접수처에서 등록한 환자를 진료실에서도 볼 수 있을까")
    void containerSharesRepository(){

        // TODO @Test + @DisplayName 에 질문 문장
        //   given : new AnnotationConfigApplicationContext(AppConfig.class) 로 컨테이너를 만들고
        //           getBean(ReceptionService.class), getBean(ClinicService.class) 로 꺼낸다
        //   when  : 접수처에서 "kim" 을 등록한다
        //   then  : 진료실의 환자 수는? (B단계와 같은 then)

        ApplicationContext applicationContext = new AnnotationConfigApplicationContext(AppConfig.class);
        ReceptionService receptionService = applicationContext.getBean(ReceptionService.class);
        ClinicService clinicService = applicationContext.getBean(ClinicService.class);

        receptionService.register("kim");
        Assertions.assertThat(clinicService.patientCount())
                .as("접수처와 진료실이 같은 기록부 하나를 받았으므로 kim 이 진료실에서도 보인다")
                .isEqualTo(1);

    }
}
