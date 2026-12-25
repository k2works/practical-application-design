package com.example.accounting.period.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 会計年度状態。
 */
@ValueObject
public enum 会計年度状態 {
    稼働中,
    年次確定
}
