package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.分類の商品の照会;
import com.example.salesmanagement.shared.商品コードの一覧;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 案内の抽出へ、分類に属する商品を答える。共有の窓口を商品のコンテキストで満たす（ADR-017）。 */
@Component
public class 分類の商品の確認 implements 分類の商品の照会 {

    private final 商品リポジトリ 商品一覧;

    public 分類の商品の確認(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public 商品コードの一覧 商品(String 分類コード) {
        return 商品一覧.分類の商品コードを探す(分類コード);
    }
}
