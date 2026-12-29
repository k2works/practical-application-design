package com.example.productionmanagement.material.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 製品を作るのに使う資材。 */
@AggregateRoot
public record 資材(@Identity 資材コード コード, 資材の内容 内容) {
}
