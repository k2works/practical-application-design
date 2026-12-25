package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試作の記録。職人が残す、試作の結果のメモと原価の見込み。
 */
@ValueObject
public record 試作の記録(String メモ, 金額 原価見込み) {

    private static final int メモの上限 = 500;
    private static final long 原価の上限 = 100_000_000L;

    public 試作の記録 {
        if (メモ == null || メモ.isBlank()) {
            throw new 業務ルール違反("試作のメモがありません");
        }
        if (メモ.length() > メモの上限) {
            throw new 業務ルール違反("試作のメモは、" + メモの上限 + " 文字までです");
        }
        if (原価見込み == null) {
            throw new 業務ルール違反("原価の見込みがありません");
        }
        if (原価見込み.円() < 0 || 原価見込み.円() > 原価の上限) {
            throw new 業務ルール違反("原価の見込みは、0 円以上 " + 原価の上限 + " 円以下で入れてください");
        }
    }
}
