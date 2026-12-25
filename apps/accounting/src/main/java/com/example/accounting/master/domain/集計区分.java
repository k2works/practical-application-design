package com.example.accounting.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 集計区分。
 * 仕訳に使えるのは計上科目だけ。
 */
@ValueObject
public enum 集計区分 {
    見出科目,
    集計科目,
    計上科目
}
