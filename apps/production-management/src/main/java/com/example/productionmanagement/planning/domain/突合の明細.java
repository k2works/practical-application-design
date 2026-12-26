package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.inventory.domain.引当の割り当て一覧;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの受注明細と、引き当てた数。候補は、いま引き当てると割り当たる在庫。 */
@ValueObject
public record 突合の明細(
        受注明細番号 番号, LocalDate 納期, int 受注数, 受注明細状態 状態, int 引当数, 引当の割り当て一覧 候補) {

    static 突合の明細 作る(受注明細 明細, int 引当数, 引当の割り当て一覧 候補) {
        return new 突合の明細(明細.番号(), 明細.納期(), 明細.数量().値(), 明細.状態(), 引当数, 候補);
    }

    public boolean 引き当てられる() {
        return 状態 == 受注明細状態.受注済;
    }

    /** 出荷を指示する前で、残りをロットで作っていないとき。 */
    public boolean 取り消せる() {
        return 引当数 > 0 && (状態 == 受注明細状態.受注済 || 状態 == 受注明細状態.引当済);
    }
}
