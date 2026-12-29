package com.example.productionmanagement.material.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 資材の発注。 */
@AggregateRoot
public record 資材発注(@Identity 発注番号 番号, 発注の内容 内容, 発注の状態 状態, int 版) {
}
