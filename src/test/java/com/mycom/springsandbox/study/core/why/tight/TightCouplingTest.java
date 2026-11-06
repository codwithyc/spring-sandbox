package com.mycom.springsandbox.study.core.why.tight;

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

    //   given : 접수처와 진료실을 만든다
    //   when  : 접수처에서 "kim" 을 등록한다
    //   then  : 진료실의 환자 수가 1 일 것이라고 예상한다 → assertThat(...).isEqualTo(1)
}
