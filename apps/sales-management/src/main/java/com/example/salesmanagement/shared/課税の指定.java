package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 登録する商品の課税（税区分・税率区分・円未満の丸め方）。 */
@ValueObject
public record 課税の指定(税区分 区分, 税率区分 税率, 円未満の丸め方 丸め方) {
}
