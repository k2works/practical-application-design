package com.example.accounting.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 税区分。
 * 消費税の扱いの区分。税率と控除割合は、課税取引マスタが持つ。
 */
@AggregateRoot
public record 税区分(@Identity 税区分コード コード, String 名称) {
}
