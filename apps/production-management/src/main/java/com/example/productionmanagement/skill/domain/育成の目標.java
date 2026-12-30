package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** どの技能を、どのレベルまで。 */
@ValueObject
public record 育成の目標(技能番号 技能, 技能レベル レベル) {
}
