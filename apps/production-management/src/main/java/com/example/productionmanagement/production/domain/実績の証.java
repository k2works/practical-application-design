package com.example.productionmanagement.production.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 実績に付ける番号と、登録した日時。 */
@ValueObject
public record 実績の証(実績番号 番号, LocalDateTime 日時) {
}
