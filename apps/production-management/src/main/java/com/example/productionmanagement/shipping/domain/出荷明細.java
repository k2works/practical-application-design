package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.inventory.domain.引当の残り;
import org.jmolecules.ddd.annotation.ValueObject;

/** 引当ごとの、出荷する数。 */
@ValueObject
public record 出荷明細(int 行番号, 受注明細番号 受注明細, 引当の残り 引当) {
}
