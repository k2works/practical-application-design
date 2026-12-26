package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットが応える受注明細。押さえる順をそろえるために、番号の順に並べる。空なら、見込だけのロット。 */
@ValueObject
public record 対応受注明細一覧(List<対応受注明細> 値) {

    public 対応受注明細一覧 {
        値 = List.copyOf(値.stream()
                .sorted(Comparator.comparing(対応受注明細::番号, Comparator
                        .comparing((受注明細番号 番号) -> 番号.受注番号().値()).thenComparing(受注明細番号::行番号)))
                .toList());
    }

    /** ロットの数に収まるように、番号の後の受注明細から減らす。 */
    public 対応受注明細一覧 収める(int ロット数量) {
        return new 対応受注明細一覧(IntStream.range(0, 値.size())
                .mapToObj(位置 -> new 収まる分(値.get(位置), ロット数量 - new 対応受注明細一覧(値.subList(0, 位置)).合計()))
                .filter(収まる分 -> 収まる分.数() > 0)
                .map(収まる分 -> new 対応受注明細(収まる分.元().番号(), Math.min(収まる分.元().対応数量(), 収まる分.数())))
                .toList());
    }

    /** 1 つの明細と、そこに残っているロットの数。 */
    private record 収まる分(対応受注明細 元, int 数) {
    }

    /** 別のロットに残した数を除く。残らない受注明細は外す。 */
    public 対応受注明細一覧 差し引く(対応受注明細一覧 残した分) {
        return new 対応受注明細一覧(値.stream()
                .map(一つ -> new 残り(一つ.番号(), 一つ.対応数量() - 残した分.数(一つ.番号())))
                .filter(残り -> 残り.数() > 0)
                .map(残り -> new 対応受注明細(残り.番号(), 残り.数()))
                .toList());
    }

    private int 数(受注明細番号 番号) {
        return 値.stream().filter(一つ -> 一つ.番号().equals(番号)).mapToInt(対応受注明細::対応数量).sum();
    }

    private record 残り(受注明細番号 番号, int 数) {
    }

    public int 合計() {
        return 値.stream().mapToInt(対応受注明細::対応数量).sum();
    }
}
