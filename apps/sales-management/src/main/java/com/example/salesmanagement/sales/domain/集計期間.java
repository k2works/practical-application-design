package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 売上を見る期間。開始と終了を含む。日・週（月曜始まり）・月・任意で作る（US-20、IT5 Q6）。
 * 前期は、日なら前の週の同じ曜日、月なら前の月、それ以外は直前の同じ長さの期間とする。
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

    /**
     * 比べる相手の期間。日は前の週の同じ曜日、月は前の月（日数が違っても月どうし）、
     * 週と任意の期間は直前の同じ長さの期間（Q13）。
     */
    public 集計期間 前の期間() {
        if (日である()) {
            return 日(開始.minusWeeks(1));
        }
        if (月である()) {
            return 月(開始.minusMonths(1));
        }
        return new 集計期間(開始.minusDays(日数()), 開始.minusDays(1));
    }

    /** 比べる相手の名前。日と週は「前週比」、月は「前月比」、任意の期間は「前期比」。 */
    public String 比べる名前() {
        return 比べる相手の名前() + "比";
    }

    /** 率の差の名前。日と週は「前週との差」、月は「前月との差」、任意の期間は「前期との差」。割合の「比」と区別する。 */
    public String 差の名前() {
        return 比べる相手の名前() + "との差";
    }

    /** 比べる相手の呼び方。日と週は「前週」、月は「前月」、任意の期間は「前期」。 */
    public String 比べる相手の名前() {
        if (日である() || 週である()) {
            return "前週";
        }
        return 月である() ? "前月" : "前期";
    }

    /**
     * 期間に 12 月の日が 1 日でもあるか。歳暮の大口の注文で、顧客別の表が偏ることを画面で伝える（US-21）。
     * 期間は 366 日までなので、開始の年の 12 月 1 日が終了以前なら、12 月の日がある。
     */
    public boolean 十二月を含む() {
        return !LocalDate.of(開始.getYear(), Month.DECEMBER, 1).isAfter(終了);
    }

    private boolean 日である() {
        return 開始.equals(終了);
    }

    private boolean 週である() {
        return 開始.getDayOfWeek() == DayOfWeek.MONDAY && 日数() == 7;
    }

    private boolean 月である() {
        return 開始.getDayOfMonth() == 1 && 終了.equals(開始.with(TemporalAdjusters.lastDayOfMonth()));
    }

    private static void 必須(LocalDate 日) {
        if (日 == null) {
            throw new 業務ルール違反("日付を指定してください");
        }
    }
}
