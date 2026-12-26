package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.ギフトセットの内容;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ギフトセットの登録の入力。数量は、構成商品の候補の行ごとに受け、空の行は入れない。
 */
public record ギフトセットの入力(
        String name,
        String kana,
        String price,
        String taxType,
        String taxRateType,
        String specification,
        Map<String, String> quantity) {

    public ギフトセットの入力 {
        quantity = new LinkedHashMap<>(Objects.requireNonNullElse(quantity, Map.of()));
    }

    public static ギフトセットの入力 初期値() {
        return 初期値("");
    }

    /** 商品名だけ決まっている入力（商品企画から、ギフトセットの登録を開くとき）。 */
    public static ギフトセットの入力 初期値(String 商品名) {
        return new ギフトセットの入力(商品名, "", "", "外税", "軽減税率", "", Map.of());
    }

    /** 画面はいつも写しを受け取る。順は、画面の行の順のまま。 */
    @Override
    public Map<String, String> quantity() {
        return new LinkedHashMap<>(quantity);
    }

    /** 構成の変更は、数量だけを受け取る。 */
    public 構成明細の一覧 構成() {
        return new 構成明細の一覧(明細());
    }

    public ギフトセットの内容 内容() {
        return new ギフトセットの内容(名称(), 税(), 単価(), 規格(), new 構成明細の一覧(明細()));
    }

    private 商品名 名称() {
        return new 商品名(name, kana);
    }

    /** 個数売りだけなので、円未満の丸めは切り捨てで固定する。 */
    private 税の扱い 税() {
        return new 税の扱い(
                商品の入力.選ぶ(税区分.class, taxType, "税区分"),
                商品の入力.選ぶ(税率区分.class, taxRateType, "税率区分"),
                円未満の丸め方.切り捨て);
    }

    private 単価 単価() {
        return new 単価(商品の入力.整数の金額(price, 商品の入力.単価の理由));
    }

    private 規格と原価 規格() {
        return new 規格と原価(specification, null);
    }

    private List<構成明細> 明細() {
        return quantity.entrySet().stream()
                .filter(行 -> !行.getValue().isBlank())
                .map(行 -> new 構成明細(new 商品コード(行.getKey()), 数(行.getValue())))
                .toList();
    }

    /** 数でない値は、範囲外の数量と同じ理由で断る。 */
    private static int 数(String 値) {
        try {
            return Integer.parseInt(値.strip());
        } catch (NumberFormatException e) {
            業務ルール違反 違反 = new 業務ルール違反(構成明細.数量の理由);
            違反.initCause(e);
            throw 違反;
        }
    }
}
