package com.example.productionmanagement.metrics.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納品した明細の並び。 */
@ValueObject
public record 納品した明細一覧(List<納品した明細> 値) {

    public 納品した明細一覧 {
        値 = List.copyOf(値);
    }

    /** 納期までに納品した明細の割合（百分率、小数 1 桁に切り捨て）。明細がなければ、ない。 */
    public Optional<String> 遵守率() {
        if (値.isEmpty()) {
            return Optional.empty();
        }
        long 千分率 = (値.size() - (long) 遅れた明細().値().size()) * 1000 / 値.size();
        return Optional.of(千分率 / 10 + "." + 千分率 % 10);
    }

    public 納品した明細一覧 遅れた明細() {
        return new 納品した明細一覧(値.stream().filter(納品した明細::遅れた).toList());
    }
}
