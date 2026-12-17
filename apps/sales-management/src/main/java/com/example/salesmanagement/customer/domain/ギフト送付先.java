package com.example.salesmanagement.customer.domain;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** 顧客が贈答で使う送付先（集まりの中の実体）。顧客ごとに番号を持ち、使わなくなったら無効にする（消さない）。 */
@Entity
public record ギフト送付先(@Identity int 番号, 宛名 宛名, 住所 住所, 電話番号 電話番号, boolean 有効) {
}
