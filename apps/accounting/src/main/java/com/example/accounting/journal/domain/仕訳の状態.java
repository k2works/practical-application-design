package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳の状態。
 */
@ValueObject
public enum 仕訳の状態 {
    下書き,
    確定
}
