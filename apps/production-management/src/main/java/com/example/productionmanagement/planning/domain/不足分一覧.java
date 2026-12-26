package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当数一覧;
import com.example.productionmanagement.inventory.domain.製品別在庫一覧;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注残;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注残のある製品の不足分。不足のある製品を先に、最も早い納期の順に並べる。 */
@ValueObject
public record 不足分一覧(List<不足分> 値) {

    public 不足分一覧 {
        値 = List.copyOf(値);
    }

    /** 受注残から引き当てた数を引き、未引当の在庫と、完成していないロットの数を差し引く。 */
    public static 不足分一覧 求める(受注残 残り, 引当数一覧 引当, 製品別在庫一覧 在庫, 製品ごとの数量 計画中) {
        return new 不足分一覧(残り.値().stream()
                .filter(明細 -> 残りの数(明細, 引当) > 0)
                .collect(Collectors.groupingBy(受注明細::製品コード))
                .entrySet().stream()
                .map(製品別 -> new 不足分(製品別.getKey(),
                        製品別.getValue().stream().mapToLong(明細 -> 残りの数(明細, 引当)).sum(),
                        在庫.未引当数(製品別.getKey()), 計画中.数量(製品別.getKey()), 最早納期(製品別.getValue())))
                .sorted(Comparator.comparing((不足分 不足) -> 不足.不足数() == 0)
                        .thenComparing(不足分::最早納期).thenComparing(不足 -> 不足.製品コード().値()))
                .toList());
    }

    public 不足分一覧 不足のある製品() {
        return new 不足分一覧(値.stream().filter(不足 -> 不足.不足数() > 0).toList());
    }

    /** 受注残がなければ、空になる。 */
    public 不足分一覧 製品の分(製品コード 製品) {
        return new 不足分一覧(値.stream().filter(不足 -> 不足.製品コード().equals(製品)).toList());
    }

    private static int 残りの数(受注明細 明細, 引当数一覧 引当) {
        return 明細.引当の残り(引当.数(new 引当先(明細.番号().受注番号().値(), 明細.番号().行番号())));
    }

    private static LocalDate 最早納期(List<受注明細> 明細) {
        return 明細.stream().map(受注明細::納期).min(Comparator.naturalOrder()).orElseThrow();
    }
}
