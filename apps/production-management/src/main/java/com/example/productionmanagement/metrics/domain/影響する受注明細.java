package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/** 遅れたロットに応える受注明細。対応数は、そのロットから充てる数。 */
@ValueObject
public record 影響する受注明細(
        String 受注番号, int 行番号, String 顧客名, int 対応数, LocalDate 納期, Integer 納品日数) {

    /** 納期から納品先に届くまでの日数を引いた、出荷の最後の日。 */
    public LocalDate 出荷期限() {
        return 納期.minusDays(Objects.requireNonNullElse(納品日数, 0));
    }

    /** 仕上見込みが出荷期限より後か、見込みが立たない。 */
    public boolean 納期リスク(仕上見込み 見込み) {
        return 見込み.間に合わない(出荷期限());
    }
}
