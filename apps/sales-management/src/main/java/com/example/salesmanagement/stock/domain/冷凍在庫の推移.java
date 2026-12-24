package com.example.salesmanagement.stock.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 冷凍在庫の週次推移。週末（日曜）ごとの残数の合計を、古い週から並べる。
 */
@ValueObject
public record 冷凍在庫の推移(List<週末の残数> 週) {

    public 冷凍在庫の推移 {
        週 = 週 == null ? List.of() : List.copyOf(週);
    }

    /**
     * 今日以前でいちばん近い日曜から、7 日ずつ遡った週末ごとに、その 24 時（翌日 0 時）までの残数を求めて、古い週から並べる。
     * 今日が日曜なら、今日が最後の週末。残数の求め方は、呼び出し側が渡す（履歴の導出は保管庫の仕事）。
     */
    public static 冷凍在庫の推移 求める(LocalDate 今日, int 週数, ToIntFunction<LocalDateTime> 残数を導く) {
        LocalDate 最後 = 今日.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        List<週末の残数> 週 = new ArrayList<>();
        for (int 前 = 週数 - 1; 前 >= 0; 前--) {
            LocalDate 週末 = 最後.minusWeeks(前);
            週.add(new 週末の残数(週末, 残数を導く.applyAsInt(週末.plusDays(1).atStartOfDay())));
        }
        return new 冷凍在庫の推移(週);
    }
}
