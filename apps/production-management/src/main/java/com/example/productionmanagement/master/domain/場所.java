package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 工程を行う場所。 */
@ValueObject
public record 場所(場所コード コード, String 名称) {
}
