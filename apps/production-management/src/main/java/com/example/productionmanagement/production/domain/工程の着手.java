package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の着手の記録。書き換えない。 */
@ValueObject
public record 工程の着手(
        実績番号 番号, ロット番号 ロット, int 工順, LocalDateTime 日時, 担当者コード 担当者, 確定要求ID 要求) implements 工程の記録 {
}
