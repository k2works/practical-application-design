package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 売上を見る期間。開始と終了を含む。日・週（月曜始まり）・月・任意で作る（US-20、IT5 Q6）。
 * 前期は、直前の同じ長さの期間とする。
 */
@ValueObject
public record 集計期間(LocalDate 開始, LocalDate 終了) {

    /** 任意の期間の長さの上限（日）。 */
    public static final int 日数の上限 = 366;

    public 集計期間 {
        if (開始 == null || 終了 == null) {
            throw new 業務ルール違反("日付を指定してください");
        }
        if (開始.isAfter(終了)) {
            throw new 業務ルール違反("期間の開始は、終了の日以前にしてください");
        }
        if (ChronoUnit.DAYS.between(開始, 終了) + 1 > 日数の上限) {
            throw new 業務ルール違反("期間は " + 日数の上限 + " 日までにしてください");
        }
    }

    public static 集計期間 日(LocalDate 日) {
        return 任意(日, 日);
    }

    /** 日付を含む週。月曜から日曜まで。 */
    public static 集計期間 週(LocalDate 日) {
        必須(日);
        LocalDate 月曜 = 日.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return new 集計期間(月曜, 月曜.plusDays(6));
    }

    /** 日付を含む月。月初から月末まで。 */
    public static 集計期間 月(LocalDate 日) {
        必須(日);
        return new 集計期間(日.withDayOfMonth(1), 日.with(TemporalAdjusters.lastDayOfMonth()));
    }

    public static 集計期間 任意(LocalDate 開始, LocalDate 終了) {
        return new 集計期間(開始, 終了);
    }

    public int 日数() {
        return (int) (ChronoUnit.DAYS.between(開始, 終了) + 1);
    }

    /** 直前の、同じ長さの期間。 */
    public 集計期間 前の期間() {
        return new 集計期間(開始.minusDays(日数()), 開始.minusDays(1));
    }

    private static void 必須(LocalDate 日) {
        if (日 == null) {
            throw new 業務ルール違反("日付を指定してください");
        }
    }
}
