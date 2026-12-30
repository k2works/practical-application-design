package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.確定要求ID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検査で不合格になった分の、不良の記録。書き換えない。 */
@ValueObject
public record 不良(確定要求ID 要求, 検査番号 検査, 不良の原因 原因, 不良の内容 内容) {
}
