package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の進捗の並び。 */
@ValueObject
public record 工程の進捗一覧(List<工程の進捗> 値) {

    public 工程の進捗一覧 {
        値 = List.copyOf(値);
    }

    /** 対象週に予定した工程と、それより前から遅れたままの工程。 */
    public 工程の進捗一覧 見る分(対象週 週, LocalDate 基準日) {
        return new 工程の進捗一覧(値.stream()
                .filter(工程 -> !工程.予定日().isBefore(週.開始()) || 工程.遅れている(基準日))
                .toList());
    }

    public long 遅れの件数(LocalDate 基準日) {
        return 値.stream().filter(工程 -> 工程.遅れている(基準日)).count();
    }
}
