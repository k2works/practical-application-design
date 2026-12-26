package com.example.productionmanagement.planning.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの対象週の、計画の版。古い順に並ぶ。 */
@ValueObject
public record 版一覧(List<計画の版> 値) {

    public 版一覧 {
        値 = List.copyOf(値);
    }

    /** 最初の版の後で、計画に載った工程。 */
    public boolean 後から載った(ロット番号 ロット, int 工順) {
        return 値.size() > 1 && 値.getFirst().行().含まない(ロット, 工順)
                && !値.getLast().行().含まない(ロット, 工順);
    }

    public Optional<計画の版> 版(int 番号) {
        return 値.stream().filter(一つ -> 一つ.番号().番号() == 番号).findFirst();
    }

    public Optional<計画の版> 最新() {
        return 値.isEmpty() ? Optional.empty() : Optional.of(値.getLast());
    }
}
