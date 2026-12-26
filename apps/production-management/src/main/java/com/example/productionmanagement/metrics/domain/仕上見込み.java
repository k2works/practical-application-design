package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットを仕上げられる見込みの日。予定のない工程が残っていると、日は null。 */
@ValueObject
public record 仕上見込み(LocalDate 日, boolean 作り終えた) {

    boolean 間に合わない(LocalDate 期限) {
        return !作り終えた && (日 == null || 日.isAfter(期限));
    }
}
