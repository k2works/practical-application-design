package com.example.productionmanagement.master.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の集まり。工程の順序で並ぶ。 */
@ValueObject
public record 工程一覧(List<工程> 値) {

    public 工程一覧 {
        値 = List.copyOf(値);
    }

    public String 名称(工程コード コード) {
        return 選ぶ(コード).名称();
    }

    public Optional<工程> 探す(工程コード コード) {
        return 値.stream().filter(工程 -> 工程.コード().equals(コード)).findFirst();
    }

    public boolean 含む(工程コード コード) {
        return 探す(コード).isPresent();
    }

    public 工程 選ぶ(工程コード コード) {
        return 探す(コード)
                .orElseThrow(() -> new IllegalStateException("工程マスタにない工程です: " + コード.値()));
    }
}
