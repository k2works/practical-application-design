package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が決める、製品の内容。 */
@ValueObject
public record 製品の内容(製品名 名称, 製品区分 区分, 材質 材質, 価格帯 価格帯) {
}
