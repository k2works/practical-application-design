package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.domain.生産ロット;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** ロットが、どの受注明細に何個、見込で何個を作るかの文。 */
final class ロットの内訳 {

    private ロットの内訳() {
    }

    static String 作る(生産ロット ロット) {
        Stream<String> 受注の分 = ロット.対応().値().stream()
                .map(対応 -> "受注 " + 対応.番号().表記() + " に " + 対応.対応数量() + " 個");
        Stream<String> 見込の分 = Stream.of(ロット.見込の数()).filter(数 -> 数 > 0).map(数 -> "見込 " + 数 + " 個");
        return Stream.concat(受注の分, 見込の分).collect(Collectors.joining("、"));
    }
}
