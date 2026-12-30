package com.example.accounting.period.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 締め操作。
 * 月次の締めで行う操作。
 */
@ValueObject
public enum 締め操作 {
    申請,
    取り下げ,
    承認,
    差し戻し
}
