package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.jmolecules.ddd.annotation.ValueObject;

/** 計画を立てる週。月曜から始まる 7 日間で、どの日を渡しても、その日を含む週になる。 */
@ValueObject
public record 対象週(LocalDate 開始日) {

    private static final int 最初の年 = 2000;
    private static final int 最後の年 = 2099;
    private static final int 月曜から日曜まで = 6;

    public 対象週 {
        if (!扱える(開始日)) {
            throw new 業務ルール違反("対象週は、2000 年から 2099 年までの週にしてください");
        }
        開始日 = 開始日.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** 桁の打ち間違いを防ぐため、計画で扱う日付の範囲を決める。 */
    public static boolean 扱える(LocalDate 日) {
        return 日.getYear() >= 最初の年 && 日.getYear() <= 最後の年;
    }

    public LocalDate 終了日() {
        return 開始日.plusDays(月曜から日曜まで);
    }

    public boolean 含む(LocalDate 日) {
        return !日.isBefore(開始日) && !日.isAfter(終了日());
    }
}
