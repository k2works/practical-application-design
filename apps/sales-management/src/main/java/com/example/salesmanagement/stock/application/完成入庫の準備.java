package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import org.springframework.stereotype.Service;

/**
 * 補充入庫画面を開くときの選択肢を集める。
 */
@Service
public class 完成入庫の準備 {

    private final 商品リポジトリ 商品一覧;
    private final 入荷リポジトリ 保管場所一覧;

    public 完成入庫の準備(商品リポジトリ 商品一覧, 入荷リポジトリ 保管場所一覧) {
        this.商品一覧 = 商品一覧;
        this.保管場所一覧 = 保管場所一覧;
    }

    public 完成入庫の選択肢 選択肢() {
        return new 完成入庫の選択肢(商品一覧.入荷できる商品の一覧(), 保管場所一覧.保管場所の一覧());
    }
}
