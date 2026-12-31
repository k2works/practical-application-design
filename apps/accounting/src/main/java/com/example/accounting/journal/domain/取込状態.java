package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込みの状態。 */
@ValueObject
public enum 取込状態 {
    取込済,
    取消
}
