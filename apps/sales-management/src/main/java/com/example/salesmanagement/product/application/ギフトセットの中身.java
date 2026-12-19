package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;

/**
 * 今の版の 1 行。販売終了した商品は、新しい版に入れられない。
 */
public record ギフトセットの中身(商品 構成商品, int 数量, boolean 販売終了) {
}
