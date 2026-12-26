package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.売上に使う商品;
import com.example.salesmanagement.shared.売上に使う商品の照会;
import com.example.salesmanagement.shared.商品コード;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 売上を起こす側へ、商品の名称・税・丸め方を答える。共有の窓口を商品のコンテキストで満たす。 */
@Component
public class 売上に使う商品の確認 implements 売上に使う商品の照会 {

    private final 商品リポジトリ 商品一覧;

    public 売上に使う商品の確認(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<売上に使う商品> 商品(商品コード 商品コード) {
        return 商品一覧.商品コードで探す(商品コード).map(商品 -> new 売上に使う商品(
                商品.内容().名称().名称(), 商品.内容().扱い().販売単位(),
                商品.内容().税().税区分(), 商品.内容().税().税率区分(), 商品.内容().税().丸め方()));
    }
}
