package com.example.salesmanagement.shared;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客ごとの最終来店日。販売のない顧客は含まない。 */
@ValueObject
public record 最終来店日の集まり(Map<顧客番号, LocalDate> 来店日) {

    public 最終来店日の集まり {
        来店日 = Map.copyOf(来店日);
    }

    /** その顧客が最後に来店した日。販売がなければ空。 */
    public Optional<LocalDate> 顧客の(顧客番号 顧客番号) {
        return Optional.ofNullable(来店日.get(顧客番号));
    }
}
