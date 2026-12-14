package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売の本体、消費税、税込の合計。
 */
@ValueObject
public record 販売の金額(金額 本体, 金額 消費税, 金額 税込) {
}
