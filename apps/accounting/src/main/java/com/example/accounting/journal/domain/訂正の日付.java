package com.example.accounting.journal.domain;

import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 訂正の日付。
 * 赤伝と黒伝の起票日。
 */
@ValueObject
public record 訂正の日付(LocalDate 値) {

    /** 元の月が記帳できれば元の日付。できなければ、元の日付より後の、記帳できる最も古い期間の初日。なければ、空。 */
    public static Optional<訂正の日付> 既定(会計期間の一覧 一覧, LocalDate 元の日付) {
        return 一覧.値().stream()
                .filter(一つ -> 一つ.記帳できる() && 含む(一つ.範囲(), 元の日付))
                .map(一つ -> new 訂正の日付(元の日付))
                .findFirst()
                .or(() -> 一覧.値().stream()
                        .filter(一つ -> 一つ.記帳できる() && 一つ.範囲().開始日().isAfter(元の日付))
                        .map(一つ -> new 訂正の日付(一つ.範囲().開始日()))
                        .findFirst());
    }

    /** 取引より前に打ち消しが帳簿に現れないようにする。 */
    public void 確かめる(起票日 元の日付) {
        if (値.isBefore(元の日付.値())) {
            throw new 業務ルール違反("訂正の日付は、元の仕訳の起票日（%s）より前にできません。".formatted(元の日付.値()));
        }
    }

    public 起票日 起票日() {
        return new 起票日(値);
    }

    private static boolean 含む(期間 範囲, LocalDate 日付) {
        return !日付.isBefore(範囲.開始日()) && !日付.isAfter(範囲.終了日());
    }
}
