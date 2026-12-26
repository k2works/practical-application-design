package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの製品の、まだ割り当てていない数があるロット。古いロットの順に並ぶ。 */
@ValueObject
public record 引き当てられる在庫(List<製品在庫> 値) {

    public 引き当てられる在庫 {
        値 = List.copyOf(値);
    }

    /** 希望の順に、古いロットから割り当てる。足りなければ、あるだけを割り当てる。 */
    public 引当の割り当て一覧 割り当てる(引当の希望一覧 希望) {
        Deque<製品在庫> 残り = new ArrayDeque<>(値);
        List<引当の割り当て> 結果 = new ArrayList<>();
        希望.値().forEach(一件 -> 古い在庫から取る(残り, 一件, 結果));
        return new 引当の割り当て一覧(結果);
    }

    /** 1 個も割り当たらない受注明細が 1 つでもあれば、断る。 */
    public 引当の割り当て一覧 すべてに割り当てる(引当の希望一覧 希望) {
        引当の割り当て一覧 結果 = 割り当てる(希望);
        if (希望.値().stream().anyMatch(一件 -> 結果.先の割り当て(一件.先()).値().isEmpty())) {
            throw new 業務ルール違反("在庫が足りないので、選んだ受注明細のすべてには引き当てられません。未引当の在庫は "
                    + 値.stream().mapToInt(製品在庫::未引当数).sum() + " 個です");
        }
        return 結果;
    }

    private static void 古い在庫から取る(Deque<製品在庫> 残り, 引当の希望 希望, List<引当の割り当て> 結果) {
        if (希望.数() == 0 || 残り.isEmpty()) {
            return;
        }
        製品在庫 古い在庫 = 残り.removeFirst();
        int 数 = Math.min(希望.数(), 古い在庫.未引当数());
        結果.add(new 引当の割り当て(古い在庫.鍵(), 希望.先(), 数));
        製品在庫 引当後 = 古い在庫.引き当てる(数);
        if (引当後.未引当数() > 0) {
            残り.addFirst(引当後);
        }
        古い在庫から取る(残り, new 引当の希望(希望.先(), 希望.数() - 数), 結果);
    }
}
