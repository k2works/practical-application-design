package com.example.productionmanagement.planning.domain;

import java.util.stream.IntStream;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの対象週の、計画の版。古い順に並ぶ。 */
@ValueObject
public record 版一覧(List<計画の版> 値) {

    public 版一覧 {
        値 = List.copyOf(値);
    }

    /** 最初の版の後で、追加したか、予定、段取順、数量を変えた工程。 */
    public boolean 後から変わった(ロット番号 ロット, int 工順) {
        return 版(値.size()).isPresent() && !値.getLast().行().含まない(ロット, 工順)
                && IntStream.rangeClosed(2, 値.size()).anyMatch(番号 -> 差分(番号).変えた(ロット, 工順));
    }

    /** 1 つ前の版との違い。初版は、違いがない。 */
    public 計画差分 差分(int 番号) {
        return 版(番号)
                .flatMap(今 -> 版(番号 - 1).map(前 -> 今.行().差分(前.行())))
                .orElseGet(() -> new 計画差分(List.of()));
    }

    public Optional<計画の版> 版(int 番号) {
        return 値.stream().filter(一つ -> 一つ.番号().番号() == 番号).findFirst();
    }

    public Optional<計画の版> 最新() {
        return 値.isEmpty() ? Optional.empty() : Optional.of(値.getLast());
    }
}
