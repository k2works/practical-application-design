package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品区分の照会;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 売上の集計へ、商品の区分を答える。共有の窓口を商品のコンテキストで満たす。 */
@Component
public class 商品区分の確認 implements 商品区分の照会 {

    private final 商品リポジトリ 商品一覧;

    public 商品区分の確認(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> 区分(商品コード 商品コード) {
        return 商品一覧.商品コードで探す(商品コード).map(商品 -> 商品.内容().扱い().区分().name());
    }
}
