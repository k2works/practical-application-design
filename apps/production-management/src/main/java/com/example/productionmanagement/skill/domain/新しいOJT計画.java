package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.shared.確定要求ID;
import org.jmolecules.ddd.annotation.ValueObject;

/** これから作る OJT の計画。 */
@ValueObject
public record 新しいOJT計画(確定要求ID 要求, 指導の組 組, 育成の目標 目標, 育成の期間 期間) {
}
