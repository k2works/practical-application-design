package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.選べる人;
import com.example.productionmanagement.shared.選べる人の一覧;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 選べる担当者。 */
@ValueObject
public record 担当者一覧(List<担当者> 値) {

    public 担当者一覧 {
        値 = List.copyOf(値);
    }

    /** 担当者を選ぶ欄に出す人。 */
    public 選べる人の一覧 選べる人() {
        return new 選べる人の一覧(値.stream()
                .map(担当者 -> new 選べる人(担当者.コード().値(), 担当者.氏名(), 担当者.部門コード())).toList());
    }

    /** 画面で選んだ担当者コードから決める。 */
    public 担当者 選ぶ(担当者コード コード) {
        return 値.stream()
                .filter(担当者 -> 担当者.コード().equals(コード))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("担当者を選んでください"));
    }
}
