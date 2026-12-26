package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** すべての工程。 */
@ValueObject
public record 工程一覧(List<工程> 値) {

    public 工程一覧 {
        値 = List.copyOf(値);
    }

    public String 名称(工程コード コード) {
        return 選ぶ(コード).名称();
    }

    public 工程 選ぶ(工程コード コード) {
        return 値.stream()
                .filter(工程 -> 工程.コード().equals(コード))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("工程マスタにない工程です: " + コード.値()));
    }
}
