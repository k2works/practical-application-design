package com.example.accounting.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 費用区分。
 * 費用の科目だけが持つ。損益分岐点の分析に使う（ADR-003）。
 */
@ValueObject
public enum 費用区分 {
    変動費,
    固定費,
    対象外
}
