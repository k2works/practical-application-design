package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** 承継したい技能。 */
@Entity
public record 技能(@Identity 技能番号 番号, String 名称) {
}
