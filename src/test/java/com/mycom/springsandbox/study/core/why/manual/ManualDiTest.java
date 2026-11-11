package com.mycom.springsandbox.study.core.why.manual;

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
    // TODO @Test + @DisplayName 에 질문 문장
    //   given : 기록부를 «한 번» new 하고, 그 기록부를 접수처·진료실 생성자에 넘긴다
    //   when  : 접수처에서 "kim" 을 등록한다
    //   then  : 진료실의 환자 수는? (A단계 separateRepositories 와 같은 then)
}
