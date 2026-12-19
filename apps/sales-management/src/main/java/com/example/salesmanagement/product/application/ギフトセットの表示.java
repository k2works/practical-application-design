package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;
import java.util.List;

/**
 * 一覧に出すギフトセット 1 件。内訳は「商品名 × 数量」。
 */
public record ギフトセットの表示(商品 商品, List<String> 内訳) {

    public ギフトセットの表示 {
        内訳 = List.copyOf(内訳);
    }
}
