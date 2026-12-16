package com.example.salesmanagement.customer.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 案内を送ってよいかの希望。初期値は不可で、顧客が望んだときだけ可にする（US-10）。 */
@ValueObject
public enum 案内可否 {
    可,
    不可;

    /** 画面や CSV の文字から区分に戻す。空や未知の値は、案内しない側（不可）に倒す。 */
    public static 案内可否 から(String 文字) {
        return 可.name().equals(文字) ? 可 : 不可;
    }
}
