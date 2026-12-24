package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.product.domain.入荷できる商品の一覧;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 引当画面の選択肢（在庫を管理する商品）を用意する。
 */
@Service
public class 引当の準備 {

    private final 商品リポジトリ 商品一覧;

    public 引当の準備(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    @Transactional(readOnly = true)
    public 入荷できる商品の一覧 選べる商品() {
        return 商品一覧.入荷できる商品の一覧();
    }

    /** 引当の内容の画面に出す商品名。見つからなければ、商品コードをそのまま返す。 */
    @Transactional(readOnly = true)
    public String 商品名(商品コード 商品コード) {
        return 商品一覧.入荷できる商品を探す(商品コード).map(入荷できる商品::名称).orElse(商品コード.値());
    }
}
