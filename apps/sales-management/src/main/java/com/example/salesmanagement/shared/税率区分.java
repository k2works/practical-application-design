package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 税率区分。率は日付ごとに決まる。
 */
@ValueObject
public enum 税率区分 {
    標準税率,
    軽減税率,
    非課税
}
