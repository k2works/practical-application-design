package com.example.salesmanagement.ecorder.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 名寄せの行の種類。統合は顧客に結び、解除はその結びを取り消す。 */
@ValueObject
public enum 名寄せの種類 {
    統合, 解除
}
