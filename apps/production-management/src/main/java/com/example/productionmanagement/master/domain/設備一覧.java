package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** すべての設備。 */
@ValueObject
public record 設備一覧(List<設備> 値) {

    public 設備一覧 {
        値 = List.copyOf(値);
    }

    /** その工程で使える設備。 */
    public 設備一覧 工程の設備(工程コード 工程) {
        return new 設備一覧(値.stream().filter(設備 -> 設備.工程().equals(工程)).toList());
    }

    public String 名称(設備コード コード) {
        return 値.stream()
                .filter(設備 -> 設備.コード().equals(コード))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("設備マスタにない設備です: " + コード.値()))
                .名称();
    }

    public boolean 含む(設備コード コード) {
        return 値.stream().anyMatch(設備 -> 設備.コード().equals(コード));
    }
}
