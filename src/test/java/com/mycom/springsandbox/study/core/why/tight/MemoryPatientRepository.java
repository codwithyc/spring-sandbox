package com.mycom.springsandbox.study.core.why.tight;

import java.util.ArrayList;
import java.util.List;

/**
 * ② 종이 기록부 (구현)
 *
 * 문장: 종이 기록부는 «환자 기록부 서식(PatientRepository)을 따른다». → implements
 *       환자 이름 «여러 개를 담는» 공간을 «갖고 있다».
 *       저장하면 그 공간에 이름을 넣고, 환자 수는 그 공간에 담긴 개수다.
 *
 * implements PatientRepository
 *   = 표지에 «이 기록부는 병원이 정한 환자 기록부 서식을 따릅니다» 라고 적는 것.
 *   서식에 있는 칸(save, count)을 전부 만들어야 컴파일된다.
 *   서식을 따르므로 «환자 기록부(PatientRepository)» 자리에 넣을 수 있다.
 */
public class MemoryPatientRepository implements PatientRepository{

    // TODO «여러 개를 담는 공간을 갖고 있다» → 컬렉션 필드
    //      이름을 담으니 List<String>, 실제 객체는 new ArrayList<>(), private final
    private final List<String> names = new ArrayList<>();

    @Override
    public void save(String name) {
        // TODO 서식의 «저장» 칸 → 받은 name 을 공간에 넣기 (add)
        names.add(name);
    }

    @Override
    public int count() {
        // TODO 서식의 «환자 수» 칸 → 공간에 담긴 개수 돌려주기 (size)
        return names.size();
    }
}
