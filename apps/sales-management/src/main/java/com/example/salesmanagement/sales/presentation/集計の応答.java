package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.区分の売上;
import com.example.salesmanagement.sales.domain.商品の売上;
import com.example.salesmanagement.sales.domain.売上の集計;
import com.example.salesmanagement.sales.domain.前期比;
import java.math.BigDecimal;
import java.util.List;

/** 売上の集計の応答。合計・前期比・区分別・商品別。商品別は、多いときに上位へ絞り、残りは「その他」。 */
public record 集計の応答(
        String from,
        String to,
        int days,
        long total,
        long previousTotal,
        long change,
        String changeRate,
        boolean comparable,
        String comparisonLabel,
        String ratio,
        String previousFrom,
        String previousTo,
        boolean reconciled,
        List<区分> categories,
        List<商品> products) {

    public 集計の応答 {
        categories = List.copyOf(categories);
        products = List.copyOf(products);
    }

    /** 区分別の 1 行。 */
    public record 区分(String category, String unit, BigDecimal quantity, long amount) {
    }

    /** 商品別の 1 行。「その他」は、商品コードと数量を持たない。 */
    public record 商品(String productCode, String name, String category, String unit, BigDecimal quantity, long amount) {
    }

    static 集計の応答 から(売上の集計 集計) {
        前期比 比 = 集計.前期比();
        集計期間 前の期間 = 集計.期間().前の期間();
        return new 集計の応答(
                集計.期間().開始().toString(),
                集計.期間().終了().toString(),
                集計.期間().日数(),
                集計.合計(),
                集計.前期の合計(),
                比.増減(),
                前期比の表示.増減(比),
                比.比べられる(),
                集計.期間().比べる名前(),
                前期比の表示.比率(比),
                前の期間.開始().toString(),
                前の期間.終了().toString(),
                集計.一致している(),
                集計.区分別().stream().map(集計の応答::区分にする).toList(),
                集計.表示する商品別().stream().map(集計の応答::商品にする).toList());
    }

    private static 区分 区分にする(区分の売上 行) {
        return new 区分(行.区分(), 行.単位(), 整数にする(行.数量()), 行.金額());
    }

    private static 商品 商品にする(商品の売上 行) {
        return new 商品(
                行.その他() ? null : 行.商品コード().値(), 行.商品名(), 行.区分(), 行.単位(),
                行.数量() == null ? null : 整数にする(行.数量()), 行.金額());
    }

    /** 数量は g か個なので、小数の 0 は出さない。 */
    private static BigDecimal 整数にする(BigDecimal 数量) {
        BigDecimal 整えた = 数量.stripTrailingZeros();
        return 整えた.scale() < 0 ? 整えた.setScale(0) : 整えた;
    }
}
