package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.domain.工程の日程;
import com.example.productionmanagement.diemaking.domain.金型案件;
import java.time.LocalDate;
import java.util.stream.Collectors;

/** 案件の一覧の 1 行。 */
record 案件の表示の行(String number, String customer, String product, LocalDate due, 状況 status) {

    record 状況(String state, boolean late, String processes, Long days) {
    }

    static 案件の表示の行 作る(金型案件 案件, String 顧客名, LocalDate 今日) {
        String 工程の状況 = 案件.日程().値().stream()
                .map(日程 -> 日程.工程() + " " + 表す(日程, 今日))
                .collect(Collectors.joining("、"));
        return new 案件の表示の行(案件.番号().値(), 顧客名, 案件.内容().製品名(), 案件.内容().納期().希望納期(),
                new 状況(案件.状態().name(), 案件.遅れ(今日), 工程の状況, 案件.製作期間()));
    }

    private static String 表す(工程の日程 日程, LocalDate 今日) {
        if (日程.終わった()) {
            return "済";
        }
        if (日程.予定日() == null) {
            return "予定なし";
        }
        return 日程.遅れ(今日) ? "遅れ（" + 日程.予定日() + "）" : 日程.予定日().toString();
    }
}
