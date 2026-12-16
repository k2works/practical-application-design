package com.example.salesmanagement.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客の詳細に出す、提案履歴の 1 行。商品名は読点でつないだ表示、反応は現在の反応。 */
@ValueObject
public record 提案の記録の表示(String 提案番号, LocalDate 提案日, String 商品名, String 調理法, String 反応) {
}
