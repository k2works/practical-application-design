package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程の基準;
import com.example.productionmanagement.master.domain.標準工程の設定;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備一覧;
import com.example.productionmanagement.master.domain.金型コード;
import java.util.List;
import java.util.Optional;

/** 標準工程の画面の 1 行。使わない工程では、順番が空になる。 */
public record 工程の設定の表示(
        String code, String name, boolean hasSetup, String order, String capacity, String setup, String mold,
        List<設備の候補> machines) {

    /** 設備と、候補に選んでいるか。 */
    public record 設備の候補(String code, String name, boolean selected) {
    }

    public 工程の設定の表示 {
        machines = List.copyOf(machines);
    }

    static 工程の設定の表示 作る(工程 工程, 標準工程の設定 設定, 設備一覧 設備) {
        Optional<工程の基準> 基準 = 設定.探す(工程.コード());
        List<String> 候補 = 基準.stream().flatMap(値 -> 値.設備候補().値().stream()).map(設備コード::値).toList();
        return new 工程の設定の表示(工程.コード().値(), 工程.名称(), 工程.コード().金型を使う(),
                基準.isEmpty() ? "" : String.valueOf(設定.順番(工程.コード())),
                基準.map(工程の基準::基準日程).map(値 -> String.valueOf(値.加工数())).orElse(""),
                基準.map(値 -> 値.段取().標準時間()).map(値 -> String.valueOf(値.分())).orElse(""),
                基準.map(値 -> 値.段取().使用金型()).map(金型コード::値).orElse(""),
                設備.工程の設備(工程.コード()).値().stream().map(一台 -> 候補にする(一台, 候補)).toList());
    }

    /** 断ったときに、入力した値を直せるように残す。画面を開いた後に工程が増えていても、ずれないよう、工程コードで探す。 */
    工程の設定の表示 入力を残す(標準工程の入力 入力) {
        int 行 = 入力.process().indexOf(code);
        return new 工程の設定の表示(code, name, hasSetup, 標準工程の入力.値(入力.order(), 行),
                標準工程の入力.値(入力.capacity(), 行), 標準工程の入力.値(入力.setup(), 行),
                標準工程の入力.値(入力.mold(), 行),
                machines.stream().map(一台 -> new 設備の候補(
                        一台.code(), 一台.name(), 入力.machine().contains(一台.code()))).toList());
    }

    private static 設備の候補 候補にする(設備 一台, List<String> 候補) {
        return new 設備の候補(一台.コード().値(), 一台.名称(), 候補.contains(一台.コード().値()));
    }
}
