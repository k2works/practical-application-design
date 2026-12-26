package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注残;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注残のある製品の不足分。最も早い納期の順に並ぶ。 */
@ValueObject
public record 不足分一覧(List<不足分> 値) {

    public 不足分一覧 {
        値 = List.copyOf(値);
    }

    /** 未引当在庫と、完成していないロットの数を差し引く。 */
    public static 不足分一覧 求める(受注残 残り, 製品ごとの数量 未引当在庫, 製品ごとの数量 計画中) {
        return new 不足分一覧(残り.値().stream()
                .collect(Collectors.groupingBy(受注明細::製品コード))
                .entrySet().stream()
                .map(製品別 -> new 不足分(製品別.getKey(), 合計(製品別.getValue()),
                        未引当在庫.数量(製品別.getKey()), 計画中.数量(製品別.getKey()), 最早納期(製品別.getValue())))
                .sorted(Comparator.comparing(不足分::最早納期).thenComparing(不足 -> 不足.製品コード().値()))
                .toList());
    }

    private static long 合計(List<受注明細> 明細) {
        return 明細.stream().mapToLong(一行 -> 一行.数量().値()).sum();
    }

    private static LocalDate 最早納期(List<受注明細> 明細) {
        return 明細.stream().map(受注明細::納期).min(Comparator.naturalOrder()).orElseThrow();
    }
}
