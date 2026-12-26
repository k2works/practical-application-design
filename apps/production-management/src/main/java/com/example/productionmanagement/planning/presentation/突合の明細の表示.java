package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.突合の明細;
import java.util.stream.Collectors;

/** 受注明細と割り当ての状況。candidate は、いま引き当てると割り当たる在庫のロットと数。 */
public record 突合の明細の表示(String number, String order, int line, String deliveryDate, int quantity, int allocated,
        int planned, int waiting, String state, boolean releasable, String candidate, boolean late) {

    static 突合の明細の表示 作る(突合の明細 明細, ロット一覧 納期超過) {
        return new 突合の明細の表示(番号(明細), 明細.番号().受注番号().値(), 明細.番号().行番号(), 明細.納期().toString(),
                明細.受注数(), 明細.割り当て().引当数(), 明細.割り当て().計画中の数(), 明細.割り当て().待ちの数(),
                明細.状態().name(), 明細.取り消せる(), 候補(明細), 納期超過.対応する(明細.番号()));
    }

    static String 番号(突合の明細 明細) {
        return 明細.番号().受注番号().値() + "/" + 明細.番号().行番号();
    }

    private static String 候補(突合の明細 突合) {
        return 突合.候補().値().stream().map(一つ -> 一つ.鍵().ロット().値() + " から " + 一つ.数() + " 個")
                .collect(Collectors.joining("、"));
    }
}
