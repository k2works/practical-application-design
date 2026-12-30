package com.example.productionmanagement.diemaking.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の順の日程。 */
@ValueObject
public record 工程の日程一覧(List<工程の日程> 値) {

    public 工程の日程一覧 {
        値 = List.copyOf(値);
    }

    static 工程の日程一覧 最初() {
        return new 工程の日程一覧(Stream.of(案件の工程.values())
                .map(工程 -> new 工程の日程(工程, null, null, null)).toList());
    }

    public 工程の日程 探す(案件の工程 工程) {
        return 値.stream().filter(日程 -> 日程.工程() == 工程).findFirst().orElseThrow();
    }

    boolean 前の工程が終わっている(案件の工程 工程) {
        return 値.stream().filter(日程 -> 日程.工程().compareTo(工程) < 0).allMatch(工程の日程::終わった);
    }

    工程の日程一覧 置き換える(工程の日程 新しい日程) {
        return new 工程の日程一覧(値.stream()
                .map(日程 -> 日程.工程() == 新しい日程.工程() ? 新しい日程 : 日程)
                .toList());
    }

    /** その工程より前で、最後に終わった工程の実績日。 */
    Optional<LocalDate> 直前の実績日(案件の工程 工程) {
        return 値.stream().filter(日程 -> 日程.工程().compareTo(工程) < 0 && 日程.終わった())
                .map(工程の日程::実績日).max(LocalDate::compareTo);
    }

    boolean 後の工程が終わっていない(案件の工程 工程) {
        return 値.stream().filter(日程 -> 日程.工程().compareTo(工程) > 0).noneMatch(工程の日程::終わった);
    }

    /** 作り直すので、予定日と実績を消して立て直す。担当は残す。 */
    工程の日程一覧 作り直す() {
        return new 工程の日程一覧(値.stream()
                .map(日程 -> new 工程の日程(日程.工程(), null, 日程.担当(), null))
                .toList());
    }

    public boolean 遅れ(LocalDate 今日) {
        return 値.stream().anyMatch(日程 -> 日程.遅れ(今日));
    }
}
