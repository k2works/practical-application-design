package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 選べる担当者。 */
@ValueObject
public record 担当者一覧(List<担当者> 値) {

    public 担当者一覧 {
        値 = List.copyOf(値);
    }

    /** 画面で選んだ担当者コードから決める。 */
    public 担当者 選ぶ(担当者コード コード) {
        return 値.stream()
                .filter(担当者 -> 担当者.コード().equals(コード))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("担当者を選んでください"));
    }
}
