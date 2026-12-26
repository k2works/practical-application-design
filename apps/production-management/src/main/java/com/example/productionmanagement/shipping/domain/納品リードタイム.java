package com.example.productionmanagement.shipping.domain;

import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷してから届くまでの日数（暦日）。決まっていなければ、0 日とみなす。 */
@ValueObject
public record 納品リードタイム(int 日数, boolean 決まっている) {

    public static 納品リードタイム 読む(Integer 日数) {
        return Optional.ofNullable(日数).map(値 -> new 納品リードタイム(値, true)).orElse(new 納品リードタイム(0, false));
    }

    LocalDate 届く日(LocalDate 出荷日) {
        return 出荷日.plusDays(日数);
    }

    LocalDate 出荷の期限(LocalDate 納期) {
        return 納期.minusDays(日数);
    }
}
