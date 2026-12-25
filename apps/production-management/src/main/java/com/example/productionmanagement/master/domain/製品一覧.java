package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録した順の製品。 */
@ValueObject
public record 製品一覧(List<製品> 値) {

    public 製品一覧 {
        値 = List.copyOf(値);
    }

    /** 画面で選んだ製品コードから決める。 */
    public 製品 選ぶ(製品コード コード) {
        return 値.stream()
                .filter(製品 -> 製品.コード().equals(コード))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("製品を選んでください"));
    }
}
