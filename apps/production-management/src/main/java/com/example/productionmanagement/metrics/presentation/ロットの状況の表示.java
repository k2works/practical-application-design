package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.工程の状況;
import com.example.productionmanagement.metrics.domain.工程の状況一覧;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/** 受注に応えるロットと、その工程。 */
public record ロットの状況の表示(String number, int quantity, String status, List<工程の表示> processes) {

    public ロットの状況の表示 {
        processes = List.copyOf(processes);
    }

    static List<ロットの状況の表示> ロットごとに分ける(工程の状況一覧 工程) {
        return 工程.値().stream()
                .collect(Collectors.groupingBy(工程の状況::ロット番号, LinkedHashMap::new, Collectors.toList()))
                .values().stream().map(ロットの状況の表示::作る).toList();
    }

    private static ロットの状況の表示 作る(List<工程の状況> 工程) {
        工程の状況 最初 = 工程.getFirst();
        return new ロットの状況の表示(最初.ロット番号(), 最初.ロット数量(), 最初.ロット状態().name(),
                工程.stream().map(工程の表示::作る).toList());
    }
}
