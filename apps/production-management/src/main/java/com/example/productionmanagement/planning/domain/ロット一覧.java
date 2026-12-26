package com.example.productionmanagement.planning.domain;

import java.util.List;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** 生産ロットの並び。 */
@ValueObject
public record ロット一覧(List<生産ロット> 値) {

    public ロット一覧 {
        値 = List.copyOf(値);
    }

    /** 1 つでも工程が対象週に入るロット。 */
    public ロット一覧 週のロット(対象週 週) {
        return new ロット一覧(値.stream().filter(ロット -> ロット.工程().週に入る(週)).toList());
    }

    /** まだ確定していないロット。 */
    public ロット一覧 計画中() {
        return new ロット一覧(値.stream().filter(ロット -> ロット.状態() == 生産ロット状態.計画).toList());
    }

    /** 計画を確定し、現場に出したロット。 */
    public ロット一覧 確定済() {
        return new ロット一覧(値.stream().filter(ロット -> ロット.状態() != 生産ロット状態.計画).toList());
    }

    public boolean 空() {
        return 値.isEmpty();
    }

    ロット一覧 予定がそろわない() {
        return new ロット一覧(値.stream().filter(ロット -> !ロット.工程().予定がそろっている()).toList());
    }

    String 番号の並び() {
        return 値.stream().map(ロット -> ロット.番号().値()).collect(Collectors.joining("、"));
    }

    /** 対象週に入る工程を、計画の版に載せる形にする。 */
    計画行一覧 計画行(対象週 週) {
        return new 計画行一覧(値.stream()
                .flatMap(ロット -> ロット.工程().値().stream()
                        .filter(一工程 -> 一工程.予定().週に入る(週))
                        .map(一工程 -> new 計画行(ロット.番号(), 一工程.工順(), ロット.数量(), 一工程.予定())))
                .toList());
    }
}
