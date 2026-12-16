package com.example.salesmanagement.sales.application;

import com.example.salesmanagement.sales.domain.商品の売上;
import com.example.salesmanagement.sales.domain.売上の実績;
import com.example.salesmanagement.shared.商品区分の照会;
import java.util.HashMap;
import java.util.Map;

/**
 * 売上の行に、商品の区分を付ける。区分は、商品のコンテキストの窓口から引き、同じ商品は 1 度だけ引く。
 * 区分が分からない商品は「区分不明」にする。1 回の照会の間だけ使う。
 */
final class 区分の控え {

    private static final String 区分が不明 = "区分不明";

    private final 商品区分の照会 窓口;
    private final Map<String, String> 引いた区分 = new HashMap<>();

    区分の控え(商品区分の照会 窓口) {
        this.窓口 = 窓口;
    }

    商品の売上 商品の売上にする(売上の実績 実績) {
        String 区分 = 引いた区分.computeIfAbsent(
                実績.商品コード().値(), コード -> 窓口.区分(実績.商品コード()).orElse(区分が不明));
        return new 商品の売上(実績.商品コード(), 実績.商品名(), 区分, 実績.単位(), 実績.数量(), 実績.金額());
    }
}
