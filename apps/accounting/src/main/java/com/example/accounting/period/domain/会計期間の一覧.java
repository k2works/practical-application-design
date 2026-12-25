package com.example.accounting.period.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 会計期間の一覧。
 * 年度と月度の順に並ぶ。
 */
@ValueObject
public record 会計期間の一覧(List<会計期間> 値) {

    public 会計期間の一覧 {
        値 = List.copyOf(値);
    }
}
