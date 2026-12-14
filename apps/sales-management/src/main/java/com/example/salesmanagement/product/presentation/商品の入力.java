package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;

/**
 * 商品登録の画面の入力。画面の値はすべて文字列で受け、ドメインの値にするときに検査する。
 */
public record 商品の入力(
        String name,
        String kana,
        String saleUnit,
        String temperatureZone,
        String taxType,
        String taxRateType,
        String rounding,
        String retailUnitPrice) {

    private static final String 単価の理由 = "単価は 1 円以上の整数で入力してください";

    /** 画面を開いたときの値。 */
    public static 商品の入力 初期値() {
        return new 商品の入力("", "", "個数売り", "冷蔵", "外税", "軽減税率", "切り捨て", "");
    }

    /** IT1 の画面で登録できるのは、加工品だけ。 */
    public 商品の内容 内容() {
        return new 商品の内容(
                new 商品名(name, kana),
                new 取扱区分(商品区分.加工品, 販売単位.valueOf(saleUnit), 温度帯.valueOf(temperatureZone)),
                new 税の扱い(税区分.valueOf(taxType), 税率区分.valueOf(taxRateType), 円未満の丸め方.valueOf(rounding)));
    }

    public 単価 単価() {
        try {
            return new 単価(new 金額(Long.parseLong(retailUnitPrice.strip())));
        } catch (NumberFormatException e) {
            業務ルール違反 違反 = new 業務ルール違反(単価の理由);
            違反.initCause(e);
            throw 違反;
        }
    }
}
