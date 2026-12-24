package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import java.util.Comparator;
import org.jmolecules.ddd.annotation.Service;

/**
 * 先入先出の規則（Rule）。期限が今日以降で残数が 1 以上のロットを、期限の早い順に並べる。
 * 同じ期限は、ロット番号の順。
 */
@Service
public final class 先入先出の規則 {

    private 先入先出の規則() {
    }

    public static 引当候補の一覧 候補を選ぶ(引当候補の一覧 全部, LocalDate 今日) {
        return new 引当候補の一覧(全部.候補().stream()
                .filter(候補 -> !候補.期限().切れている(今日))
                .filter(候補 -> !候補.残数().使い切った())
                .sorted(Comparator.comparing((引当候補 候補) -> 候補.期限().日())
                        .thenComparing(候補 -> 候補.ロット().値()))
                .toList());
    }
}
