package com.example.salesmanagement.product.datasource;

import java.time.LocalDate;

/**
 * 商品と店頭の単価の 1 行。
 */
public record 商品の行(
        String 商品コード,
        String 商品名,
        String 商品名カナ,
        String 商品分類コード,
        String 販売単位,
        String 温度帯,
        String 税区分,
        String 税率区分,
        String 円未満丸め,
        long 販売単価,
        LocalDate 適用開始日,
        LocalDate 適用終了日,
        String 規格,
        Long 標準原価,
        LocalDate 販売終了日) {
}
