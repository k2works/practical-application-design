package com.example.productionmanagement.demand.presentation;

import com.example.productionmanagement.demand.domain.週の需要;
import com.example.productionmanagement.demand.domain.需要;
import java.time.LocalDate;
import java.util.List;

/** 需要計画の一覧の 1 行。 */
record 需要の表示の行(String productName, 月 month, int forecast, int quantity, 状態 state, List<週の需要> weeks) {

    record 月(String code, LocalDate first, String label) {
    }

    record 状態(boolean confirmed, boolean revised, int version) {
    }

    static 需要の表示の行 作る(需要 需要, String 製品名) {
        return new 需要の表示の行(製品名, new 月(需要.製品().値(), 需要.月(), 需要.月().toString().substring(0, 7)), 需要.予測数(),
                需要.数量(), new 状態(需要.確定().確定済(), 需要.予測が改訂された(), 需要.確定().版()), 需要.週別().値());
    }
}
