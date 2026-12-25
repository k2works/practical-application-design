package com.example.accounting.period.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 会計期間状態。
 * 締めの進み具合。「記帳可」の期間だけに記帳できる。
 */
@ValueObject
public enum 会計期間状態 {
    記帳可,
    締め申請中,
    締め済,
    年次確定
}
