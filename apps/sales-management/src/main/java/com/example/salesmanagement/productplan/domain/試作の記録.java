package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試作の記録。職人が残す、試作の結果のメモと原価の見込み。
 */
@ValueObject
public record 試作の記録(String メモ, 金額 原価見込み) {

    public 試作の記録 {
        if (メモ == null || メモ.isBlank()) {
            throw new 業務ルール違反("試作のメモがありません");
        }
        if (原価見込み == null) {
            throw new 業務ルール違反("原価の見込みがありません");
        }
        if (原価見込み.円() < 0) {
            throw new 業務ルール違反("原価の見込みは、0 円以上で入れてください");
        }
    }
}
