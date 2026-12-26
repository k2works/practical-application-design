package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.domain.対応受注明細一覧;
import com.example.productionmanagement.planning.domain.生産ロット;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** ロットが、どの受注明細に何個、見込で何個を作るかの文。 */
final class ロットの内訳 {

    private ロットの内訳() {
    }

    static String 作る(生産ロット ロット) {
        return 作る(ロット.対応(), ロット.数量());
    }

    static String 作る(対応受注明細一覧 対応, int 数量) {
        Stream<String> 受注の分 = 対応.値().stream()
                .map(一つ -> "受注 " + 一つ.番号().表記() + " に " + 一つ.対応数量() + " 個");
        Stream<String> 見込の分 = Stream.of(数量 - 対応.合計()).filter(数 -> 数 > 0).map(数 -> "見込 " + 数 + " 個");
        return Stream.concat(受注の分, 見込の分).collect(Collectors.joining("、"));
    }
}
