package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの出荷の明細。 */
@ValueObject
public record 出荷明細一覧(List<出荷明細> 値) {

    public 出荷明細一覧 {
        値 = List.copyOf(値);
    }

    /** 引当の残りを、すべて出荷する。 */
    static 出荷明細一覧 作る(引当の残り一覧 引当) {
        if (引当.値().isEmpty()) {
            throw new 業務ルール違反("出荷できる在庫が、引き当てられていません");
        }
        return new 出荷明細一覧(IntStream.range(0, 引当.値().size())
                .mapToObj(位置 -> new 出荷明細(位置 + 1, 引当.値().get(位置))).toList());
    }

    public int 合計() {
        return 値.stream().mapToInt(明細 -> 明細.引当().数()).sum();
    }
}
