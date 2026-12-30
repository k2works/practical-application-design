package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 技能を区別する番号。 */
@ValueObject
public record 技能番号(int 値) {
}
