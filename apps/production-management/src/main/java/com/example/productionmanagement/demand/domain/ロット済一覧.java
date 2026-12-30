package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットにした数の並び。 */
@ValueObject
public record ロット済一覧(List<ロット済の数> 値) {

    public ロット済一覧 {
        値 = List.copyOf(値);
    }

    /**
     * ロットにした数を、古い月の需要から順に差し引き、確定した需要の残りを返す。
     * 前倒しで作るロットが、後の月の需要を二重に数えないようにする。
     */
    public 需要一覧 差し引く(需要一覧 需要) {
        Map<製品コード, Integer> 残り = 値.stream()
                .collect(Collectors.toMap(ロット済の数::製品, ロット済の数::数量, Integer::sum));
        return new 需要一覧(需要.値().stream()
                .sorted(Comparator.comparing(com.example.productionmanagement.demand.domain.需要::月))
                .map(一つ -> {
                    int 使う = Math.min(一つ.数量(), 残り.getOrDefault(一つ.製品(), 0));
                    残り.merge(一つ.製品(), -使う, Integer::sum);
                    return new 割当(一つ, 使う);
                })
                .filter(割当 -> 割当.需要().確定().確定済())
                .map(割当 -> 割当.需要().ロットにしていない分(割当.ロット済()))
                .filter(一つ -> 一つ.数量() > 0)
                .toList());
    }

    private record 割当(com.example.productionmanagement.demand.domain.需要 需要, int ロット済) {
    }
}
