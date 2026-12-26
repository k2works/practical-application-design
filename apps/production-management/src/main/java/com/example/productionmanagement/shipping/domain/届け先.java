package com.example.productionmanagement.shipping.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 製品を届ける顧客と、その納品先。 */
@ValueObject
public record 届け先(String 顧客コード, int 番号, String 顧客, String 名称, 納品リードタイム リードタイム) {

    public boolean 同じ納品先(届け先 相手) {
        return 顧客コード.equals(相手.顧客コード) && 番号 == 相手.番号;
    }
}
