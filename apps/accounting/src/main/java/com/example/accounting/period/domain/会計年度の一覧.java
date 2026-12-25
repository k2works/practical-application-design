package com.example.accounting.period.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 会計年度の一覧。
 * 開始日の順に並ぶ。
 */
@ValueObject
public record 会計年度の一覧(List<会計年度> 値) {

    public 会計年度の一覧 {
        値 = List.copyOf(値);
    }
}
