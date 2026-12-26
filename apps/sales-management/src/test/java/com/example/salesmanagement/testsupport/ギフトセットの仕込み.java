package com.example.salesmanagement.testsupport;

import com.example.salesmanagement.product.application.ギフトセットの内容;
import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.List;
import java.util.UUID;

/** 構成を持つギフトセット（半調理品 1 点 × 2、3,000 円）を、アプリケーションの登録を通して 1 件用意する。 */
public final class ギフトセットの仕込み {

    private ギフトセットの仕込み() {
    }

    /** 登録したギフトセットの商品コードを返す。名称は、実行のたびに変える。 */
    public static 商品コード 仕込む(商品の登録 単品の登録, ギフトセットの登録 ギフトの登録) {
        税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);
        商品 中身 = 単品の登録.登録する(
                new 商品の内容(new 商品名("中身-" + UUID.randomUUID(), "なかみ"),
                        new 取扱区分(商品区分.半調理品, 販売単位.個数売り, 温度帯.冷凍), 税),
                new 単価(new 金額(500)));
        return ギフトの登録.登録する(new ギフトセットの内容(new 商品名("セット-" + UUID.randomUUID(), "せっと"), 税,
                new 単価(new 金額(3000)), 規格と原価.なし(),
                new 構成明細の一覧(List.of(new 構成明細(中身.商品コード(), 2))))).商品コード();
    }
}
