package com.example.salesmanagement.product.datasource;

import java.time.LocalDate;

/** 商品マスタの更新で書き換える列。区分と販売単位は含めない。 */
public record 商品の更新行(
        String 商品コード,
        String 商品名,
        String 商品名カナ,
        String 温度帯,
        String 規格,
        Long 標準原価,
        LocalDate 販売終了日) {
}
