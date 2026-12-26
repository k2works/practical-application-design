package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 現場で作業する人。 */
@ValueObject
public record 担当者(担当者コード コード, String 氏名, String 部門コード) {
}
