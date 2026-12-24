package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 受領区分。入荷した品を、どれだけ受け入れたか。
 */
@ValueObject
public enum 受領区分 {
    受領,
    一部受領,
    不受領
}
