package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 店頭で売る商品。指定日の単価を持ち、ほかのコンテキストは商品の集約の代わりにこれを受け取る。
 */
@ValueObject
public record 店頭の商品(
        商品コード 商品コード,
        String 名称,
        販売単位 販売単位,
        単価 単価,
        税区分 税区分,
        税率区分 税率区分,
        円未満の丸め方 丸め方) {
}
