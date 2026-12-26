package com.example.productionmanagement.identity.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 画面で選べる部門。 */
@ValueObject
public record 部門一覧(List<部門> 値) {

    public 部門一覧 {
        値 = List.copyOf(値);
    }

    public 部門 選ぶ(部門コード コード) {
        return 値.stream()
                .filter(部門 -> 部門.コード().equals(コード))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("所属を選んでください"));
    }
}
