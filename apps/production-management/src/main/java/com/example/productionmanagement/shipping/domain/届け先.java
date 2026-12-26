package com.example.productionmanagement.shipping.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 製品を届ける顧客と、その納品先。 */
@ValueObject
public record 届け先(String 顧客, String 名称, 納品リードタイム リードタイム) {
}
