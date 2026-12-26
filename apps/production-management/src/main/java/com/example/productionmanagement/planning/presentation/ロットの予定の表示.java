package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.application.予定の選択肢;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロット状態;
import java.util.List;
import java.util.stream.IntStream;

/** 計画の画面に出す、1 つのロット。 */
public record ロットの予定の表示(
        String number, String product, int quantity, String order, String status, boolean editable, String version,
        List<工程の表示> steps) {

    public ロットの予定の表示 {
        steps = List.copyOf(steps);
    }

    static ロットの予定の表示 作る(生産ロット ロット, 予定の選択肢 選択肢) {
        return new ロットの予定の表示(ロット.番号().値(), 選択肢.製品().選ぶ(ロット.製品コード()).内容().名称().値(), ロット.数量(),
                ロット.対応().番号().受注番号().値(), ロット.状態().name(), ロット.状態() == 生産ロット状態.計画,
                String.valueOf(ロット.バージョン()),
                ロット.工程().値().stream().map(工程 -> 工程の表示.作る(工程, 選択肢)).toList());
    }

    /** 予定を断ったときに、入力した値を直せるように残す。読んだときのバージョンも残し、他の人の更新を上書きさせない。 */
    ロットの予定の表示 入力を残す(予定の入力 入力) {
        return new ロットの予定の表示(number, product, quantity, order, status, editable, 入力.version(),
                IntStream.range(0, steps.size()).mapToObj(位置 -> steps.get(位置).入力を残す(入力, 位置)).toList());
    }
}
