package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品と月の需要。予測の数は、顧客ごとの最新の版の合計。 */
@ValueObject
public record 需要(製品コード 製品, LocalDate 月, int 予測数, 確定の内容 確定) {

    /** 確定していれば確定した数、していなければ予測の数。 */
    public int 数量() {
        return 確定.確定済() ? 確定.数量() : 予測数;
    }

    public boolean 予測が改訂された() {
        return 確定.確定済() && 確定.根拠予測数() != 予測数;
    }

    /** 生産ロットにした分を除いた需要。 */
    public 需要 ロットにしていない分(int ロット済) {
        return new 需要(製品, 月, 予測数, new 確定の内容(Math.max(数量() - ロット済, 0), 予測数, 確定.版()));
    }

    /** 月の数を、その月の月曜に均等に割り振る。割り切れない分は、早い週に 1 個ずつ足す。 */
    public 週の需要一覧 週別() {
        List<LocalDate> 月曜 = 月.with(TemporalAdjusters.firstInMonth(DayOfWeek.MONDAY))
                .datesUntil(月.plusMonths(1), java.time.Period.ofWeeks(1)).toList();
        int 均等 = 数量() / 月曜.size();
        int 余り = 数量() % 月曜.size();
        return new 週の需要一覧(IntStream.range(0, 月曜.size())
                .mapToObj(位置 -> new 週の需要(月曜.get(位置), 均等 + (位置 < 余り ? 1 : 0)))
                .toList());
    }
}
