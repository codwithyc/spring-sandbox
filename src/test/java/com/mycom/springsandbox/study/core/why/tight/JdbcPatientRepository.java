package com.mycom.springsandbox.study.core.why.tight;

import java.util.ArrayList;
import java.util.List;

public class JdbcPatientRepository implements PatientRepository{

    private final List<String> names = new ArrayList<>();

    @Override
    public void save(String name) {
        names.add(name);
    }

    @Override
    public int count() {
        return names.size();
    }
}
