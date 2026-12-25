package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 在庫の画面に出す、商品コードと商品名の対応。在庫を管理する商品だけ（商品コードの順）。
 * 画面は、コードだけでなく名前で商品を見分け、選べるようにする（IT25 のレビュー）。
 */
@Service
public class 在庫の商品名 {

    private final 商品リポジトリ 商品一覧;

    public 在庫の商品名(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    /** 商品コード → 商品名。商品コードの順。 */
    public Map<String, String> 名前の表() {
        Map<String, String> 表 = new LinkedHashMap<>();
        商品一覧.入荷できる商品の一覧().商品().forEach(商品 -> 表.put(商品.商品コード().値(), 商品.名称()));
        return 表;
    }
}
