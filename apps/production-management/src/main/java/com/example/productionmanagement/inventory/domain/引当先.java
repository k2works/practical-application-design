package com.example.productionmanagement.inventory.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫を割り当てる受注明細の番号。在庫は、受注の中身を知らない。 */
@ValueObject
public record 引当先(String 受注番号, int 行番号) {
}
