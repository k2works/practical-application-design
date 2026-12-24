package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.仕入先の照会;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import org.springframework.stereotype.Service;

/**
 * 入荷画面を開くときの選択肢を集める。
 */
@Service
public class 入荷の準備 {

    private final 商品リポジトリ 商品一覧;
    private final 仕入先の照会 仕入先一覧;
    private final 入荷リポジトリ 入荷一覧;

    public 入荷の準備(商品リポジトリ 商品一覧, 仕入先の照会 仕入先一覧, 入荷リポジトリ 入荷一覧) {
        this.商品一覧 = 商品一覧;
        this.仕入先一覧 = 仕入先一覧;
        this.入荷一覧 = 入荷一覧;
    }

    public 入荷の選択肢 選択肢() {
        return new 入荷の選択肢(商品一覧.入荷できる商品の一覧(), 仕入先一覧.一覧(), 入荷一覧.保管場所の一覧());
    }
}
