package com.example.productionmanagement.planning.domain;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細ごとの出荷期限。 */
@ValueObject
public record 出荷期限一覧(List<出荷期限> 値) {

    public 出荷期限一覧 {
        値 = List.copyOf(値);
    }

    /** いくつもの受注明細に対応するロットは、最も早い期限で逆算する。見込だけのロットには、期限がない。 */
    public Optional<LocalDate> 最も早い(対応受注明細一覧 対応) {
        return 値.stream()
                .filter(期限 -> 対応.値().stream().anyMatch(一つ -> 一つ.番号().equals(期限.番号())))
                .map(出荷期限::日)
                .min(Comparator.naturalOrder());
    }
}
