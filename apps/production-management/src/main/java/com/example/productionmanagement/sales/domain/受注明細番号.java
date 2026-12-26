package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細の番号。行番号は、受注の中で 1 から数える。 */
@ValueObject
public record 受注明細番号(受注番号 受注番号, int 行番号) {

    public String 表記() {
        return 受注番号.値() + "-" + 行番号;
    }
}
