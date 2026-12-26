package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納品が済んだ受注明細。理由は、遅れた納品に登録したもの。 */
@ValueObject
public record 納品した明細(
        String 受注番号, int 受注行番号, String 顧客名, String 製品名, LocalDate 納期, LocalDate 納品日, String 理由) {

    public boolean 遅れた() {
        return 納品日.isAfter(納期);
    }
}
