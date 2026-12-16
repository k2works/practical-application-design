package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の売上の集計（読み取りモデル）。合計は計上済みの売上の合計で、取消は赤伝で打ち消した後の値。
 * 区分別・商品別の金額の合計が、この合計と一致していることを確かめられる（US-20）。
 */
@ValueObject
public record 売上の集計(集計期間 期間, long 合計, long 前期の合計, 商品別の売上 商品別) {

    /** 画面に出す商品別の件数の上限。越えた分は「その他」にまとめる。 */
    public static final int 商品別の上限 = 50;

    public 前期比 前期比() {
        return new 前期比(合計, 前期の合計);
    }

    public 区分別の売上 区分別() {
        return 区分別(商品別);
    }

    /** 画面に出す商品別。金額の大きい順で、上限を越えた分は「その他」。 */
    public 商品別の売上 表示する商品別() {
        return 商品別.金額の大きい順().上位に絞る(商品別の上限);
    }

    public boolean 一致している() {
        return 商品別.金額の合計() == 合計;
    }

    /** 区分と単位ごとに、数量と金額を足す。金額の大きい順。 */
    public static 区分別の売上 区分別(商品別の売上 商品別) {
        Map<String, 区分の売上> 区分ごと = new LinkedHashMap<>();
        for (商品の売上 商品 : 商品別) {
            区分ごと.merge(商品.区分() + "/" + 商品.単位(),
                    new 区分の売上(商品.区分(), 商品.単位(), 数量(商品), 商品.金額()),
                    (既存, 追加) -> new 区分の売上(既存.区分(), 既存.単位(), 既存.数量().add(追加.数量()), 既存.金額() + 追加.金額()));
        }
        return new 区分別の売上(区分ごと.values().stream()
                .sorted(Comparator.comparingLong(区分の売上::金額).reversed())
                .toList());
    }

    private static BigDecimal 数量(商品の売上 商品) {
        return 商品.数量() == null ? BigDecimal.ZERO : 商品.数量();
    }
}
