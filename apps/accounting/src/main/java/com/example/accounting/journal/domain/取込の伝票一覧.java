package com.example.accounting.journal.domain;

import com.example.accounting.shared.金額;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込む仕訳の並び。 */
@ValueObject
public record 取込の伝票一覧(List<取込の伝票> 値) {

    public 取込の伝票一覧 {
        値 = List.copyOf(値);
    }

    public int 件数() {
        return 値.size();
    }

    /** 借方の合計。 */
    public 金額 合計金額() {
        return 金額.合計(値.stream().map(一つ -> 一つ.内容().明細().借方の合計()));
    }
}
