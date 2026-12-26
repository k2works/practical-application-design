package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.工程の状況;
import java.util.Objects;

/** 工程 1 つの予定と実績。 */
public record 工程の表示(
        int sequence, String process, String plannedOn, String machine, String finishedOn, String finished) {

    private static final String 未定 = "未定";

    static 工程の表示 作る(工程の状況 状況) {
        return new 工程の表示(状況.工順(), 状況.工程名(), Objects.toString(状況.予定日(), 未定),
                Objects.toString(状況.設備名(), 未定), Objects.toString(状況.完了日(), "未完了"),
                状況.加工数() == null ? "" : 状況.加工数() + " 個");
    }
}
