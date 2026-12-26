package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 画面に出す顧客の見え方。電話番号は、一部を伏せた表示だけを渡す（電話が無ければ空）。フリガナは、無ければ空。 */
@ValueObject
public record 顧客の表示(顧客番号 顧客, String 氏名, String フリガナ, String 電話の伏せた表示) {
}
