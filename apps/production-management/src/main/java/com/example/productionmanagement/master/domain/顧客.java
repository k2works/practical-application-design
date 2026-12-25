package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 顧客と、その発注条件。 */
@AggregateRoot
public record 顧客(@Identity 顧客コード コード, String 名称, 発注方式 発注方式, 納期条件区分 納期条件, 納品先 既定の納品先) {
}
