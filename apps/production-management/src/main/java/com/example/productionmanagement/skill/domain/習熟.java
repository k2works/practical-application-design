package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 担当者ごとの技能のレベル。 */
@ValueObject
public record 習熟(技能番号 技能, 担当者コード 担当, 技能レベル レベル) {
}
