package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.shared.確定要求ID;
import org.jmolecules.ddd.annotation.ValueObject;

/** これから記録する実績。 */
@ValueObject
public record 新しいOJT実績(確定要求ID 要求, OJT番号 計画, 実施の内容 実施, 受け持ち工程 工程) {
}
