package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 差異理由。帳簿と実数が違うときに、なぜ違うかを表す区分。「その他」は、備考が要る。
 */
@ValueObject
public enum 差異理由 {
    数え違い, 破損, 紛失, その他
}
