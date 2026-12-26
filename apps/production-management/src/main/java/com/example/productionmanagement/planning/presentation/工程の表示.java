package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.application.予定の選択肢;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.工程の予定;
import java.util.List;
import java.util.Objects;

/** ロットの 1 つの工程と、その予定。決めていない項目は空にする。 */
public record 工程の表示(String name, String limit, String date, String machine, String order, boolean done,
        List<設備の表示> machines) {

    public 工程の表示 {
        machines = List.copyOf(machines);
    }

    static 工程の表示 作る(ロット工程 工程, String 上限, 予定の選択肢 選択肢, boolean 終わった) {
        工程の予定 予定 = 工程.予定();
        return new 工程の表示(選択肢.工程().名称(工程.工程コード()), 上限, Objects.toString(予定.予定日(), ""),
                予定.設備() == null ? "" : 予定.設備().値(), Objects.toString(予定.段取順(), ""), 終わった,
                選択肢.設備().割り当てられる設備(工程.工程コード(), 予定.設備()).値().stream().map(設備の表示::作る).toList());
    }

    工程の表示 入力を残す(予定の入力 入力, int 位置) {
        return new 工程の表示(name, limit, 予定の入力.値(入力.date(), 位置), 予定の入力.値(入力.machine(), 位置),
                予定の入力.値(入力.order(), 位置), done, machines);
    }
}
