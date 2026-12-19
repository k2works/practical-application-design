package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品の内容;

/**
 * 一括登録するファイルの 1 行分。行番号は、誤りを知らせるために持つ。
 */
public record 取込の商品(int 行番号, 商品の内容 内容, 単価 店頭の単価) {
}
