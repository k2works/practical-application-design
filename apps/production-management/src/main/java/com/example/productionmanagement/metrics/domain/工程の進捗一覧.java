package com.example.productionmanagement.metrics.domain;

import java.util.Comparator;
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

    /** 1 つのロットの工程から、仕上の見込みを出す。過ぎた予定日は、今日以降に読み替える。 */
    public 仕上見込み 仕上見込み(LocalDate 基準日) {
        List<工程の進捗> 残り = 値.stream().filter(工程 -> 工程.加工数() == null).toList();
        if (残り.stream().anyMatch(工程 -> 工程.予定日() == null)) {
            return new 仕上見込み(null, false);
        }
        return new 仕上見込み(残り.stream()
                .map(工程 -> 工程.予定日().isBefore(基準日) ? 基準日 : 工程.予定日())
                .max(Comparator.naturalOrder())
                .orElse(null), 残り.isEmpty());
    }

    /** ロット数量のうち、良品にならない見込みの数。最後に完了した工程の加工数と比べる。 */
    public int 不足数() {
        List<工程の進捗> 完了 = 値.stream().filter(工程 -> 工程.加工数() != null).toList();
        return 完了.isEmpty() ? 0 : Math.max(0, 値.getFirst().期待数() - 完了.getLast().加工数());
    }

    public long 遅れの件数(LocalDate 基準日) {
        return 値.stream().filter(工程 -> 工程.遅れている(基準日)).count();
    }
}
