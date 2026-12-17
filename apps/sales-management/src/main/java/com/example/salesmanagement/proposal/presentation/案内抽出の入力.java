package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * S-07 の入力（検索条件）を、案内抽出条件に変える。誤りは業務ルール違反で返し、画面は入力を残して同じ画面に出す（T42）。
 * 値は文字のまま持つ。誤った入力も、そのまま画面に戻すため。保存した下書きの条件も、同じ形に戻して画面に出す。
 */
public record 案内抽出の入力(Map<String, String> 値) {

    static final String 分類 = "category";
    static final String 期間の向き = "period";
    static final String 日数 = "days";
    static final String ギフト = "gift";
    static final String 最小 = "minVisits";
    static final String 最大 = "maxVisits";

    private static final List<String> 条件の名前 = List.of(分類, 期間の向き, 日数, ギフト, 最小, 最大);

    public 案内抽出の入力 {
        値 = Map.copyOf(値);
    }

    /** 保存した下書きの条件を、入力欄の値に戻す。 */
    static 案内抽出の入力 から(案内抽出条件 条件) {
        Map<String, String> 戻した値 = new HashMap<>();
        Optional.ofNullable(条件.商品分類コード()).ifPresent(コード -> 戻した値.put(分類, コード));
        switch (条件.期間().向き()) {
            case 以内 -> 期間を戻す(戻した値, "within", 条件.期間());
            case 以上前 -> 期間を戻す(戻した値, "before", 条件.期間());
            default -> 指定なし();
        }
        switch (条件.ギフト実績()) {
            case あり -> 戻した値.put(ギフト, "yes");
            case なし -> 戻した値.put(ギフト, "no");
            default -> 指定なし();
        }
        Optional.ofNullable(条件.来店回数().最小()).ifPresent(回数 -> 戻した値.put(最小, 回数.toString()));
        Optional.ofNullable(条件.来店回数().最大()).ifPresent(回数 -> 戻した値.put(最大, 回数.toString()));
        return new 案内抽出の入力(戻した値);
    }

    /** 「問わない」は、入力欄に何も戻さない（空のままが「指定しない」を表す）。 */
    private static void 指定なし() {
        // 何もしない
    }

    private static void 期間を戻す(Map<String, String> 戻した値, String 向き, 最終購入からの期間 期間) {
        戻した値.put(期間の向き, 向き);
        戻した値.put(日数, String.valueOf(期間.日数()));
    }

    /** 画面（テンプレート）が、入力欄に値を戻すために使う。 */
    public String 値(String 名前) {
        return Optional.ofNullable(値.get(名前)).orElse("");
    }

    /** 入力欄の値のうち、空でないもの。下書きの保存や宛名一覧のリンクに、そのまま引き継ぐ。 */
    public Map<String, String> 条件の値() {
        Map<String, String> 空でない値 = new LinkedHashMap<>();
        条件の名前.stream().filter(名前 -> !値(名前).isEmpty()).forEach(名前 -> 空でない値.put(名前, 値(名前)));
        return 空でない値;
    }

    /**
     * 同じ条件のまま、除外（と下書き）だけを変えたリンク。条件の値と顧客番号と下書きの番号だけを URL に入れる（氏名は入れない）。
     * 入口が空でなければ、その名前の印（again など）を付ける。
     */
    String リンク(String パス, String 入口, List<String> 除外, String 下書き) {
        UriComponentsBuilder URL = UriComponentsBuilder.fromPath(パス);
        if (!入口.isEmpty()) {
            URL.queryParam(入口, "1");
        }
        条件の値().forEach(URL::queryParam);
        除外.forEach(番号 -> URL.queryParam("excluded", 番号));
        if (!下書き.isEmpty()) {
            URL.queryParam("draft", 下書き);
        }
        return URL.encode().build().toUriString();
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
