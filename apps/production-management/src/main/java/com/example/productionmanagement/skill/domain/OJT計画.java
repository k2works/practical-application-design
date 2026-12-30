package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** 若手ごとの OJT の計画。 */
@Entity
public record OJT計画(@Identity OJT番号 番号, 指導の組 組, 育成の目標 目標, 育成の期間 期間) {
}
