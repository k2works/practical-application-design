package com.example.salesmanagement.customer.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客が贈答で使う送付先。顧客ごとに番号を持ち、使わなくなったら無効にする（消さない）。 */
@ValueObject
public record ギフト送付先(int 番号, 宛名 宛名, 住所 住所, 電話番号 電話番号, boolean 有効) {
}
