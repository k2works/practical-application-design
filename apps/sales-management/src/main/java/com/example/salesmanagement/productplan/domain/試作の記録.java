package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 試作の記録。職人が残す、試作の結果のメモと原価の見込み。店舗の評価は、メモだけを持つ（原価は 0 円）。
 */
@ValueObject
public record 試作の記録(評価の種別 種別, String メモ, 金額 原価見込み) {

    private static final int メモの上限 = 500;
    private static final long 原価の上限 = 100_000_000L;

    public 試作の記録 {
        if (種別 == null) {
            throw new 業務ルール違反("種別がありません");
        }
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

    /** 職人の試作。 */
    public 試作の記録(String メモ, 金額 原価見込み) {
        this(評価の種別.試作, メモ, 原価見込み);
    }

    /** 店舗の評価。原価の見込みは持たない（0 円）。 */
    public static 試作の記録 店舗評価(String メモ) {
        return new 試作の記録(評価の種別.店舗評価, メモ, new 金額(0));
    }
}
