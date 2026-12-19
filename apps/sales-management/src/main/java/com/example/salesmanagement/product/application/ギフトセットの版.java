package com.example.salesmanagement.product.application;

import java.util.List;

/**
 * 版の一覧の 1 件。内訳は「商品名 × 数量」。
 */
public record ギフトセットの版(int 版, List<String> 内訳) {

    public ギフトセットの版 {
        内訳 = List.copyOf(内訳);
    }
}
