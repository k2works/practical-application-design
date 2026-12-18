package com.example.salesmanagement.testsupport;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 人数を完全一致で確かめるテストの日付（T77）。テストの DB はクラスをまたいで共有されるので、呼ぶたびに別の日を返す。
 * 前の週・前の月の販売を仕込んでも、月の期間で照会しても重ならないよう、100 日ずつ空ける。手で書いた日付（2040 年代）とは重ならない。
 */
public final class 重ならない日付 {

    private static final LocalDate 起点 = LocalDate.of(2100, 1, 15);
    private static final int 間隔の日数 = 100;
    private static final AtomicInteger 回数 = new AtomicInteger();

    private 重ならない日付() {
    }

    public static LocalDate 次() {
        return 起点.plusDays((long) 回数.getAndIncrement() * 間隔の日数);
    }
}
