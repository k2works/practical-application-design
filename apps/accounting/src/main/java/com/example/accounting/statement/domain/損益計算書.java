package com.example.accounting.statement.domain;

import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.大分類;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 損益計算書。
 * 期間の中の増減から作る。大分類の小計と科目の間に、段階の利益を示す。
 */
@ValueObject
public record 損益計算書(List<財務諸表の行> 行) {

    public 損益計算書 {
        行 = List.copyOf(行);
    }

    public static 損益計算書 作る(勘定科目の一覧 科目, 科目の増減の一覧 期間中) {
        return 作る(科目, 期間中, Set.of());
    }

    /** 比較で行をそろえるために、残高がなくても示す科目を指定して作る。 */
    public static 損益計算書 作る(勘定科目の一覧 科目, 科目の増減の一覧 期間中, Set<勘定科目コード> 常に示す) {
        List<残高のある科目> 対象 = 科目.値().stream()
                .map(一つ -> 残高のある科目.作る(一つ, 期間中))
                .filter(一つ -> !一つ.金額().ゼロである() || 常に示す.contains(一つ.コード()))
                .toList();
        List<財務諸表の行> 行 = new ArrayList<>();
        List<金額> 増える額 = new ArrayList<>();
        for (損益の段階 段階 : 損益の段階.values()) {
            段階.分類().forEach(分類 -> 増える額.add(分類を並べる(分類, 対象, 行)));
            行.add(財務諸表の行.小計(段階.name(), 金額.合計(増える額.stream())));
        }
        return new 損益計算書(行);
    }

    /** 最後の段階の利益。 */
    public 金額 当期純利益() {
        return 行.get(行.size() - 1).金額();
    }

    /** 大分類の小計と科目の行を足し、利益を増やす額を返す。費用は利益を減らす。 */
    private static 金額 分類を並べる(大分類 分類, List<残高のある科目> 対象, List<財務諸表の行> 行) {
        List<残高のある科目> 中 = 対象.stream()
                .filter(一つ -> 大分類.コードから求める(一つ.コード()) == 分類)
                .toList();
        金額 小計 = 金額.合計(中.stream().map(残高のある科目::金額));
        行.add(財務諸表の行.小計(損益の段階.見出し(分類), 小計));
        中.forEach(一つ -> 行.add(一つ.行にする()));
        return 分類.取引要素() == 取引要素区分.収益 ? 小計 : 小計.符号を反転する();
    }
}
