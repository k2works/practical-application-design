package com.example.productionmanagement.sales.domain;

import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検証を通った行の並び。 */
@ValueObject
public record 取込の明細一覧(List<取込の明細> 値) {

    public 取込の明細一覧 {
        値 = List.copyOf(値);
    }

    public LocalDate 発注日() {
        return 値.getFirst().発注日();
    }

    /** 同じ発注日の取込で、まだ登録していない行。 */
    public 取込の明細一覧 未登録の行(取込済みの行一覧 済み) {
        return new 取込の明細一覧(値.stream().filter(明細 -> 済み.探す(明細.コード()).isEmpty()).toList());
    }

    /** 登録済みで、数量が違う行。登録も上書きもしない。 */
    public 取込の明細一覧 数量の違う行(取込済みの行一覧 済み) {
        return new 取込の明細一覧(値.stream()
                .filter(明細 -> 済み.探す(明細.コード())
                        .map(行 -> 行.数量() != 明細.数量().値())
                        .orElse(false))
                .toList());
    }
}
