package com.example.productionmanagement.metrics.presentation;

import java.util.Objects;
import com.example.productionmanagement.metrics.domain.工程の進捗;
import java.time.LocalDate;

/** 進捗ボードの 1 行。 */
public record 工程の進捗の表示(
        String lot, String product, int sequence, String process, String machine, String plannedOn,
        int expected, String done, String status, boolean late) {

    static 工程の進捗の表示 作る(工程の進捗 工程, LocalDate 今日) {
        return new 工程の進捗の表示(工程.ロット番号(), 工程.品名(), 工程.工順(), 工程.工程名(), 工程.設備名(),
                Objects.toString(工程.予定日(), "未定"), 工程.期待数(), 工程.加工数() == null ? "" : 工程.加工数() + " 個",
                工程.状態().name(), 工程.遅れている(今日));
    }
}
