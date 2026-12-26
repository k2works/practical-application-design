package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの工程に属する設備。登録の画面は Bolt 3 で作る。 */
@ValueObject
public record 設備(設備コード コード, String 名称, 工程コード 工程) {
}
