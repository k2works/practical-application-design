package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.planning.domain.ロット番号;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 工程の完了の記録。書き換えない。 */
@AggregateRoot
public record 工程実績(@Identity 実績番号 番号, ロット番号 ロット, int 工順, LocalDateTime 日時, 完了の内容 内容) {
}
