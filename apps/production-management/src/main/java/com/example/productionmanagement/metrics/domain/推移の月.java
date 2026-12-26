package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 推移を見る月。月の初日を、古い順に持つ。 */
@ValueObject
public record 推移の月(List<LocalDate> 値) {

    private static final int 月の数 = 6;

    public 推移の月 {
        値 = List.copyOf(値);
    }

    /** 指定した日を含む月までの 6 か月。 */
    public static 推移の月 直近(LocalDate 日) {
        LocalDate 最後 = 日.withDayOfMonth(1);
        return new 推移の月(IntStream.range(0, 月の数).mapToObj(番号 -> 最後.minusMonths(月の数 - 1L - 番号)).toList());
    }

    public LocalDate 最初の日() {
        return 値.getFirst();
    }

    public LocalDate 次の月() {
        return 値.getLast().plusMonths(1);
    }
}
