package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品の温度帯の照会;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** EC 注文へ、商品の温度帯を答える。共有の窓口を商品のコンテキストで満たす。 */
@Component
public class 商品の温度帯の確認 implements 商品の温度帯の照会 {

    private final 商品リポジトリ 商品一覧;

    public 商品の温度帯の確認(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> 温度帯(商品コード 商品コード) {
        return 商品一覧.商品コードで探す(商品コード).map(商品 -> 商品.内容().扱い().温度帯().name());
    }
}
