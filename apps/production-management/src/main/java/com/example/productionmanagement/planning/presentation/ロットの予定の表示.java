package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.domain.完了工順;
import com.example.productionmanagement.planning.application.予定の選択肢;
import com.example.productionmanagement.planning.domain.出荷期限一覧;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロット状態;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/** 計画の画面に出す、1 つのロット。 */
public record ロットの予定の表示(
        String number, String product, int quantity, String breakdown, String status, boolean editable, String version,
        String shipBy, boolean late, boolean cancelable, List<工程の表示> steps) {

    public ロットの予定の表示 {
        steps = List.copyOf(steps);
    }

    static ロットの予定の表示 作る(生産ロット ロット, 出荷期限一覧 期限, 予定の選択肢 選択肢, 完了工順 終わった工順) {
        Optional<LocalDate> 出荷の期限 = 期限.最も早い(ロット.対応());
        return new ロットの予定の表示(ロット.番号().値(), 選択肢.製品().選ぶ(ロット.製品コード()).内容().名称().値(), ロット.数量(),
                ロットの内訳.作る(ロット), ロット.状態().name(), ロット.作り終えていない(),
                String.valueOf(ロット.バージョン()), 出荷の期限.map(LocalDate::toString).orElse(""), ロット.納期を超える(期限),
                ロット.状態() == 生産ロット状態.計画 || ロット.状態() == 生産ロット状態.指示済,
                ロット.工程().値().stream().map(工程 -> 工程の表示.作る(
                        工程, 上限(ロット, 工程.工順(), 出荷の期限), 選択肢, 終わった工順.含む(工程.工順()))).toList());
    }

    private static String 上限(生産ロット ロット, int 工順, Optional<LocalDate> 期限) {
        return 期限.map(日 -> ロット.工程().予定日の上限(工順, 日).toString()).orElse("");
    }

    /** 予定を断ったときに、入力した値を直せるように残す。読んだときのバージョンも残し、他の人の更新を上書きさせない。 */
    ロットの予定の表示 入力を残す(予定の入力 入力) {
        return new ロットの予定の表示(number, product, quantity, breakdown, status, editable, 入力.version(), shipBy, late,
                cancelable,
                IntStream.range(0, steps.size()).mapToObj(位置 -> steps.get(位置).入力を残す(入力, 位置)).toList());
    }
}
