package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.domain.案件の工程;
import com.example.productionmanagement.diemaking.domain.金型案件;
import com.example.productionmanagement.master.domain.担当者コード;
import java.time.LocalDate;
import com.example.productionmanagement.shared.業務ルール違反;

/** 工程の予定と実績の画面の入力。 */
record 工程の入力(String date, String worker) {

    金型案件 予定(金型案件 案件, String 工程) {
        return 案件.予定を立てる(案件の工程.選ぶ(工程), 画面の値.日付("予定日", date), 担当());
    }

    金型案件 実績(金型案件 案件, 案件の工程 工程, LocalDate 今日) {
        return 案件.実績を記録する(工程, 画面の値.日付("実績日", date), 担当(), 今日);
    }

    private 担当者コード 担当() {
        if (worker == null || worker.isBlank()) {
            throw new 業務ルール違反("担当者を選んでください");
        }
        return new 担当者コード(worker);
    }
}
