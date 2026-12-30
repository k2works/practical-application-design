package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 記録した OJT の実績。 */
@ValueObject
public record OJT実績(int 番号, 実施の内容 実施, 受け持ち工程 工程) {
}
