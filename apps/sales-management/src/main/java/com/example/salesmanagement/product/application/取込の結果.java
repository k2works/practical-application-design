package com.example.salesmanagement.product.application;

/**
 * 一括登録の結果。成功した件数と、誤りの行。
 */
public record 取込の結果(int 登録件数, 行の誤り一覧 誤り) {
}
