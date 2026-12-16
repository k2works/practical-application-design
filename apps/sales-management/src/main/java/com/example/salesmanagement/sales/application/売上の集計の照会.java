package com.example.salesmanagement.sales.application;

import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.売上の実績;
import com.example.salesmanagement.sales.domain.売上の集計;
import com.example.salesmanagement.sales.domain.商品の売上;
import com.example.salesmanagement.sales.domain.商品別の売上;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.商品区分の照会;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 直営小売の売上を、期間で集計する（US-20）。取消は赤伝で打ち消された値になる。
 * 商品の区分は、商品のコンテキストの窓口から引く。閲覧は監査へ残す（備考に個人情報は書かない）。
 */
@Service
public class 売上の集計の照会 {

    private static final String 区分が不明 = "区分不明";

    private final 売上リポジトリ 売上一覧;
    private final 商品区分の照会 区分;
    private final 監査の記録 監査;

    public 売上の集計の照会(売上リポジトリ 売上一覧, 商品区分の照会 区分, 監査の記録 監査) {
        this.売上一覧 = 売上一覧;
        this.区分 = 区分;
        this.監査 = 監査;
    }

    @Transactional
    public 売上の集計 照会する(集計期間 期間) {
        監査.記録する(監査操作.閲覧, new 記録の対象("売上データ", 期間.開始() + "〜" + 期間.終了()), "売上の集計を表示");
        Map<String, String> 区分の控え = new HashMap<>();
        商品別の売上 商品別 = new 商品別の売上(売上一覧.直営小売の実績(期間).stream()
                .map(実績 -> 商品の売上にする(実績, 区分の控え))
                .toList());
        return new 売上の集計(期間, 売上一覧.直営小売の合計(期間), 売上一覧.直営小売の合計(期間.前の期間()), 商品別);
    }

    private 商品の売上 商品の売上にする(売上の実績 実績, Map<String, String> 区分の控え) {
        String 商品の区分 = 区分の控え.computeIfAbsent(
                実績.商品コード().値(), コード -> 区分.区分(実績.商品コード()).orElse(区分が不明));
        return new 商品の売上(実績.商品コード(), 実績.商品名(), 商品の区分, 実績.単位(), 実績.数量(), 実績.金額());
    }
}
