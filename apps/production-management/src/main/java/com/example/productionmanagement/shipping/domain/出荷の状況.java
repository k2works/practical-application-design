package com.example.productionmanagement.shipping.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 指示した出荷の、いまの状況。出荷日と納品日は、納品実績を登録するまで null。 */
@ValueObject
public record 出荷の状況(出荷番号 番号, 出荷待ち 対象, LocalDate 出荷予定日, LocalDate 出荷日, LocalDate 納品日) {

    public boolean 納品した() {
        return 納品日 != null;
    }

    /** 遅れは記録せず、納期と納品日を比べて求める。 */
    public boolean 納期に遅れた() {
        return 納品した() && 納品日.isAfter(対象.納期());
    }
}
