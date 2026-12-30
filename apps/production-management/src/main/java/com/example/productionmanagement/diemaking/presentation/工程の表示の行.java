package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.domain.工程の日程;
import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.master.domain.担当者一覧;
import java.time.LocalDate;

/** 案件の画面の、工程の 1 行。 */
record 工程の表示の行(String process, LocalDate planned, String worker, String workerName, LocalDate done, boolean late) {

    static 工程の表示の行 作る(工程の日程 日程, 担当者一覧 候補, LocalDate 今日) {
        String コード = 日程.担当() == null ? "" : 日程.担当().値();
        String 氏名 = 候補.値().stream().filter(一人 -> 一人.コード().値().equals(コード))
                .map(担当者::氏名).findFirst().orElse(コード);
        return new 工程の表示の行(日程.工程().name(), 日程.予定日(), コード, 氏名, 日程.実績日(), 日程.遅れ(今日));
    }
}
