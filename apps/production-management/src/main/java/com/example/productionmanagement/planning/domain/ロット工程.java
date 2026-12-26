package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備一覧;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** ロットの工程。工順は 1 から数える。 */
@Entity
public record ロット工程(@Identity int 工順, 工程コード 工程コード, 工程の予定 予定, boolean 続行, int 手直し数) {

    /** 続行していない工程。 */
    public ロット工程(int 工順, 工程コード 工程コード, 工程の予定 予定) {
        this(工順, 工程コード, 予定, false, 0);
    }

    ロット工程 続行を(boolean 続けるか) {
        return new ロット工程(工順, 工程コード, 予定, 続けるか, 手直し数);
    }

    ロット工程 予定を(工程の予定 次の予定) {
        return new ロット工程(工順, 工程コード, 次の予定, 続行, 手直し数);
    }

    ロット工程 手直し数を(int 数) {
        return new ロット工程(工順, 工程コード, 予定, 続行, 数);
    }

    /** 設備が、この工程に属していて有効か。いまと同じ設備なら、無効になっていてもよい。 */
    boolean 割り当てられる(設備コード 選んだ設備, 設備一覧 設備) {
        return 選んだ設備 == null || 設備.割り当てられる設備(工程コード, 予定.設備()).含む(選んだ設備);
    }
}
