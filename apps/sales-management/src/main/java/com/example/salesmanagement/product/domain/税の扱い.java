package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品ごとの税と端数の扱い。
 */
@ValueObject
public record 税の扱い(税区分 税区分, 税率区分 税率区分, 円未満の丸め方 丸め方) {
}
