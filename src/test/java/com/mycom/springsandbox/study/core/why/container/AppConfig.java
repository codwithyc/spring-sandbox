package com.mycom.springsandbox.study.core.why.container;

import org.springframework.context.annotation.Configuration;

/**
 * ① 조립 설명서 — C단계: Spring 컨테이너가 만들고 넘겨준다
 *
 * B단계에서 테스트가 직접 하던 일
 *     PatientRepository repository = new MemoryPatientRepository();
 *     new ReceptionService(repository);
 *     new ClinicService(repository);
 * 을 «이렇게 만들어라» 는 설명서로 옮긴다. 실제로 만드는 건 컨테이너다.
 *
 * 서비스와 기록부는 새로 만들지 않는다 — B단계(manual)의 접수처·진료실, A단계(tight)의 기록부를 그대로 쓴다.
 * → C단계에서 바뀌는 건 «누가 조립하느냐» 하나뿐.
 */
@Configuration
public class AppConfig {
    // TODO «기록부를 하나 만든다» → @Bean 메서드. 반환 타입은 PatientRepository, 안에서 new MemoryPatientRepository()

    // TODO «접수처를 만들면서 기록부를 넘긴다» → @Bean 메서드. 반환 타입은 ReceptionService
    //      기록부는 메서드 파라미터(PatientRepository)로 받는다 — 컨테이너가 위에서 만든 기록부를 넣어 준다

    // TODO «진료실을 만들면서 기록부를 넘긴다» → 접수처와 같은 방식
}
