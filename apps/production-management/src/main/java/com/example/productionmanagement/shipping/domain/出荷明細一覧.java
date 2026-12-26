package com.example.productionmanagement.shipping.domain;

import java.util.stream.IntStream;
import java.util.function.Function;
import java.util.ArrayList;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの出荷の明細。 */
@ValueObject
public record 出荷明細一覧(List<出荷明細> 値) {

    public 出荷明細一覧 {
        値 = List.copyOf(値);
    }

    /** 受注明細ごとの引当の残りを、順にすべて出荷する。 */
    static 出荷明細一覧 作る(List<受注明細番号> 受注明細, Function<受注明細番号, 引当の残り一覧> 引当を読む) {
        List<出荷明細> 明細 = new ArrayList<>();
        受注明細.forEach(番号 -> 引当を読む.apply(番号).値()
                .forEach(引当 -> 明細.add(new 出荷明細(明細.size() + 1, 番号, 引当))));
        if (明細.isEmpty()) {
            throw new 業務ルール違反("出荷できる在庫が、引き当てられていません");
        }
        return new 出荷明細一覧(明細);
    }

    public int 合計() {
        return 値.stream().mapToInt(明細 -> 明細.引当().数()).sum();
    }

    int 指示した数(受注明細番号 番号) {
        return 値.stream().filter(明細 -> 明細.受注明細().equals(番号)).mapToInt(明細 -> 明細.引当().数()).sum();
    }

    /** 納品した数を、出荷明細の順に割り振る。 */
    出荷明細の実績一覧 割り振る(納品数量一覧 数量) {
        return new 出荷明細の実績一覧(数量.値().stream()
                .flatMap(一つ -> 割り振る(一つ).stream())
                .toList());
    }

    private List<出荷明細の実績> 割り振る(納品数量 数量) {
        List<出荷明細> 対象 = 値.stream().filter(明細 -> 明細.受注明細().equals(数量.受注明細())).toList();
        return IntStream.range(0, 対象.size())
                .mapToObj(位置 -> {
                    int 前まで = 対象.subList(0, 位置).stream().mapToInt(明細 -> 明細.引当().数()).sum();
                    int 数 = Math.clamp(数量.数() - (long) 前まで, 0, 対象.get(位置).引当().数());
                    return new 出荷明細の実績(対象.get(位置), 数);
                })
                .toList();
    }
}
