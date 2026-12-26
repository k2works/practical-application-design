package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品名の照会;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** EC 注文の画面へ、商品の名称を答える。共有の窓口を商品のコンテキストで満たす。 */
@Component
public class 商品名の確認 implements 商品名の照会 {

    private final 商品リポジトリ 商品一覧;

    public 商品名の確認(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> 名称(商品コード 商品コード) {
        return 商品一覧.商品名を探す(商品コード);
    }
}
