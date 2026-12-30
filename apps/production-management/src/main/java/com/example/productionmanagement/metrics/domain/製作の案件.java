package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.jmolecules.ddd.annotation.ValueObject;

/** 試作を承認した金型製作の案件。製作期間は、受領日から品質確認日まで。 */
@ValueObject
public record 製作の案件(String 案件番号, String 製品名, LocalDate 受領日, LocalDate 品質確認日) {

    public long 日数() {
        return ChronoUnit.DAYS.between(受領日, 品質確認日);
    }
}
