package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/**
 * S-07 の入力（検索条件）を、案内抽出条件に変える。誤りは業務ルール違反で返し、画面は入力を残して同じ画面に出す（T42）。
 * 値は文字のまま持つ。誤った入力も、そのまま画面に戻すため。
 */
public record 案内抽出の入力(Map<String, String> 値) {

    static final String 分類 = "category";
    static final String 期間の向き = "period";
    static final String 日数 = "days";
    static final String ギフト = "gift";
    static final String 最小 = "minVisits";
    static final String 最大 = "maxVisits";

    public 案内抽出の入力 {
        値 = Map.copyOf(値);
    }

    /** 画面（テンプレート）が、入力欄に値を戻すために使う。 */
    public String 値(String 名前) {
        return Optional.ofNullable(値.get(名前)).orElse("");
    }

    案内抽出条件 条件() {
        return 案内抽出条件.of(分類コード(), 期間(), ギフトの指定(), new 来店回数の範囲(整数(最小, "来店回数"), 整数(最大, "来店回数")));
    }

    private String 分類コード() {
        String コード = 値(分類).strip();
        if (コード.isEmpty()) {
            return null;
        }
        if (Arrays.stream(商品区分.values()).noneMatch(区分 -> 区分.分類コード().equals(コード))) {
            throw new 業務ルール違反("商品区分を選んでください");
        }
        return コード;
    }

    private 最終購入からの期間 期間() {
        return switch (値(期間の向き)) {
            case "within" -> 最終購入からの期間.以内(必須の整数(日数, "日数"));
            case "before" -> 最終購入からの期間.以上前(必須の整数(日数, "日数"));
            default -> 最終購入からの期間.問わない();
        };
    }

    private ギフト実績の指定 ギフトの指定() {
        return switch (値(ギフト)) {
            case "yes" -> ギフト実績の指定.あり;
            case "no" -> ギフト実績の指定.なし;
            default -> ギフト実績の指定.問わない;
        };
    }

    private int 必須の整数(String 名前, String 表示名) {
        return Optional.ofNullable(整数(名前, 表示名)).orElseThrow(() -> new 業務ルール違反(表示名 + "を入力してください"));
    }

    private Integer 整数(String 名前, String 表示名) {
        String 文字 = 値(名前).strip();
        if (文字.isEmpty()) {
            return null;
        }
        if (!文字.matches("-?\\d{1,9}")) {
            throw new 業務ルール違反(表示名 + "は整数で入力してください");
        }
        return Integer.valueOf(文字);
    }
}
