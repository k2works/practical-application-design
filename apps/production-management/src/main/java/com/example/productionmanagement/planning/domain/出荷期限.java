package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import java.time.LocalDate;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細を、納期に間に合わせて出荷する最後の日。 */
@ValueObject
public record 出荷期限(受注明細番号 番号, LocalDate 日) {

    /** 納期から、納品先に届くまでの日数（暦日）を引く。日数が決まっていなければ、0 日とみなす。 */
    public static 出荷期限 逆算する(受注明細番号 番号, LocalDate 納期, Integer 日数) {
        return new 出荷期限(番号, 納期.minusDays(Objects.requireNonNullElse(日数, 0)));
    }
}
