package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 発注した日と、資材が入る予定の日。 */
@ValueObject
public record 発注の期日(LocalDate 発注日, LocalDate 納期) {

    public 発注の期日 {
        if (納期.isBefore(発注日)) {
            throw new 業務ルール違反("納期は、発注日より後の日を入力してください");
        }
    }
}
