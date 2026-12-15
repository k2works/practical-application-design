package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.Arrays;
import java.util.Objects;

/**
 * 商品登録の画面の入力。画面の値はすべて文字列で受け、ドメインの値にするときに検査する。
 */
public record 商品の入力(
        String category,
        String name,
        String kana,
        String saleUnit,
        String temperatureZone,
        String taxType,
        String taxRateType,
        String rounding,
        String retailUnitPrice,
        String specification,
        String standardCost) {

    private static final String 単価の理由 = "単価は 1 円以上の整数で入力してください";

    /** 画面を開いたときの値。 */
    public static 商品の入力 初期値() {
        return new 商品の入力("加工品", "", "", "個数売り", "冷蔵", "外税", "軽減税率", "切り捨て", "", "", "");
    }

    public 商品の内容 内容() {
        return new 商品の内容(
                new 商品名(name, kana),
                new 取扱区分(
                        選ぶ(商品区分.class, category, "商品区分"),
                        選ぶ(販売単位.class, saleUnit, "販売単位"),
                        選ぶ(温度帯.class, temperatureZone, "温度帯")),
                new 税の扱い(
                        選ぶ(税区分.class, taxType, "税区分"),
                        選ぶ(税率区分.class, taxRateType, "税率区分"),
                        選ぶ(円未満の丸め方.class, rounding, "円未満の丸め")),
                new 規格と原価(specification, 原価()));
    }

    public 単価 単価() {
        return new 単価(整数の金額(retailUnitPrice, 単価の理由));
    }

    private 金額 原価() {
        return standardCost == null || standardCost.isBlank()
                ? null
                : 整数の金額(standardCost, "原価は整数で入力してください");
    }

    private static <E extends Enum<E>> E 選ぶ(Class<E> 種類, String 値, String 項目) {
        return Arrays.stream(種類.getEnumConstants())
                .filter(候補 -> 候補.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反(項目 + "を選んでください"));
    }

    private static 金額 整数の金額(String 値, String 理由) {
        try {
            return new 金額(Long.parseLong(Objects.requireNonNullElse(値, "").strip()));
        } catch (NumberFormatException e) {
            業務ルール違反 違反 = new 業務ルール違反(理由);
            違反.initCause(e);
            throw 違反;
        }
    }
}
