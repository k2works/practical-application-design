package com.example.accounting.statement.domain;

import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 財務諸表の 1 行の、当期と比較の対象の金額。 */
@ValueObject
public record 比較(金額 当期, 金額 対象) {

    public 金額 増減額() {
        return 当期.引く(対象);
    }

    public Optional<BigDecimal> 増減率() {
        return 当期.増減率(対象);
    }
}
