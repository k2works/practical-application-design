package com.example.accounting.journal.domain;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.期間;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 訂正の日付。
 * 赤伝と黒伝の起票日。
 */
@ValueObject
public record 訂正の日付(LocalDate 値) {

    /** 今日。今日が記帳できる期間の外なら、記帳できる最も古い期間の初日。記帳できる期間がなければ、空。 */
    public static Optional<訂正の日付> 既定(会計期間の一覧 一覧, LocalDate 今日) {
        return 一覧.値().stream()
                .filter(一つ -> 一つ.記帳できる() && 含む(一つ.範囲(), 今日))
                .map(一つ -> new 訂正の日付(今日))
                .findFirst()
                .or(() -> 一覧.値().stream()
                        .filter(会計期間::記帳できる)
                        .map(一つ -> new 訂正の日付(一つ.範囲().開始日()))
                        .findFirst());
    }

    public 起票日 起票日() {
        return new 起票日(値);
    }

    private static boolean 含む(期間 範囲, LocalDate 日付) {
        return !日付.isBefore(範囲.開始日()) && !日付.isAfter(範囲.終了日());
    }
}
