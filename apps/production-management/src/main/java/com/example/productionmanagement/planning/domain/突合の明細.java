package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.inventory.domain.引当の割り当て一覧;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの受注明細と、在庫とロットの割り当て。候補は、いま引き当てると割り当たる在庫。 */
@ValueObject
public record 突合の明細(
        受注明細番号 番号, LocalDate 納期, int 受注数, 受注明細状態 状態, 割り当ての状況 割り当て, 引当の割り当て一覧 候補) {

    static 突合の明細 作る(受注明細 明細, 割り当ての状況 割り当て, 引当の割り当て一覧 候補) {
        return new 突合の明細(明細.番号(), 明細.納期(), 明細.数量().値(), 明細.状態(), 割り当て, 候補);
    }

    /** 在庫を引き当てるか、ロットを作る必要がある。 */
    public boolean 割り当てを待つ() {
        return 割り当て.待ちの数() > 0;
    }

    /** 出荷を指示する前なら、引当を取り消せる。 */
    public boolean 取り消せる() {
        return 割り当て.引当数() > 0 && 状態 != 受注明細状態.出荷指示済 && 状態 != 受注明細状態.納品済;
    }
}
