package com.example.accounting.period.domain;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.決算期;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 会計期間の一覧。
 * 年度と月度の順に並ぶ。
 */
@ValueObject
public record 会計期間の一覧(List<会計期間> 値) {

    public 会計期間の一覧 {
        値 = List.copyOf(値);
    }

    public Optional<会計期間> 番号の期間(会計期間ID 番号) {
        return 値.stream().filter(一つ -> 一つ.番号().equals(番号)).findFirst();
    }

    /** 番号の期間を締め終えているか。締めは戻せないので、締め終えた期間は変わらない。 */
    public boolean 締め終えた(会計期間ID 番号) {
        return 番号の期間(番号).filter(期間 -> 期間.状態().締め終えた()).isPresent();
    }

    /** いちばん後に締め終えた期間。締めは順に行うので、直近の締めになる。 */
    public Optional<会計期間> 直近の締めた期間() {
        return 値.stream().filter(期間 -> 期間.状態().締め終えた()).max(Comparator.comparing(期間 -> 期間.範囲().開始日()));
    }

    /** 開始日の順で、直後の期間。最後の期間には無い。 */
    public Optional<会計期間> 次の期間(会計期間 対象) {
        return 値.stream().filter(一つ -> 一つ.範囲().開始日().isAfter(対象.範囲().開始日()))
                .min(Comparator.comparing(一つ -> 一つ.範囲().開始日()));
    }

    /** 対象より前の年度の期間があるか。あれば、対象の年度には繰越が要る。 */
    public boolean 前の年度がある(会計期間 対象) {
        return 値.stream().anyMatch(期間 -> 期間.番号().決算期().値() < 対象.番号().決算期().値());
    }

    /** 開始日の順に並んだ一覧の、直前の期間。最初の期間には無い。 */
    public Optional<会計期間> 前の期間(会計期間 対象) {
        return 値.stream().filter(一つ -> 一つ.範囲().開始日().isBefore(対象.範囲().開始日()))
                .max(Comparator.comparing(一つ -> 一つ.範囲().開始日()));
    }

    public Optional<会計期間> 始まる期間(LocalDate 開始日) {
        return 値.stream().filter(一つ -> 一つ.範囲().開始日().equals(開始日)).findFirst();
    }

    public Optional<会計期間> 終わる期間(LocalDate 終了日) {
        return 値.stream().filter(一つ -> 一つ.範囲().終了日().equals(終了日)).findFirst();
    }

    public Optional<会計期間> 年度の最初の期間(決算期 年度) {
        return 値.stream().filter(一つ -> 一つ.番号().決算期().equals(年度)).findFirst();
    }

    /** 決算整理を記帳する期間。締めは順に行うので、締めていない最初の期間になる。 */
    public Optional<会計期間> 整理の対象() {
        return 値.stream().filter(会計期間::記帳できる).findFirst();
    }

    /** 締め申請中の月も、締めが終わるまでは締めていない。 */
    public Optional<会計期間> 締めていない最初の期間() {
        return 値.stream().filter(一つ -> !一つ.状態().締め終えた()).findFirst();
    }

    /** 日付までに始まった最後の期間。どれも始まっていなければ、最初の期間。 */
    public Optional<会計期間> 近い期間(LocalDate 日付) {
        return 値.stream().filter(一つ -> !一つ.範囲().開始日().isAfter(日付)).reduce((前, 後) -> 後)
                .or(() -> 値.stream().findFirst());
    }
}
