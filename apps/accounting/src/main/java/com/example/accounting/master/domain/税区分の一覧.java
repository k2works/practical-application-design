package com.example.accounting.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 税区分の一覧。
 * 有効な区分だけが、表示順に並ぶ。
 */
@ValueObject
public record 税区分の一覧(List<税区分> 値) {

    public 税区分の一覧 {
        値 = List.copyOf(値);
    }

    public boolean 含む(税区分コード コード) {
        return 値.stream().anyMatch(区分 -> 区分.コード().equals(コード));
    }
}
