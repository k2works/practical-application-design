package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 登録する商品の値付け。標準原価は、無ければ null（原価なし）。 */
@ValueObject
public record 値付け(金額 標準原価, 金額 店頭の単価) {
}
