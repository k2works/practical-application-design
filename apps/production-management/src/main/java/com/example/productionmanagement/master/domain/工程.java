package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 工程。 */
@ValueObject
public record 工程(工程コード コード, String 名称) {
}
