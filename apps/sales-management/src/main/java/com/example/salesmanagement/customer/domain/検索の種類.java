package com.example.salesmanagement.customer.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 検索語で何を探すか。 */
@ValueObject
public enum 検索の種類 {
    電話番号の下4桁,
    電話番号,
    会員番号か氏名
}
