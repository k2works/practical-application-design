package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客側の製品コードと、自社の製品の対応。1 つの製品に、複数の顧客側製品コードがあってよい。 */
@ValueObject
public record 製品の対応(顧客側製品コード 顧客側, 製品コード 製品) {
}
