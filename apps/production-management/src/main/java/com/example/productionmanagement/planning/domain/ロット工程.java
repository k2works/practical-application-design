package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備一覧;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** ロットの工程。工順は 1 から数える。 */
@Entity
public record ロット工程(@Identity int 工順, 工程コード 工程コード, 工程の予定 予定) {

    /** 設備が、この工程に属していて有効か。いまと同じ設備なら、無効になっていてもよい。 */
    boolean 割り当てられる(設備コード 選んだ設備, 設備一覧 設備) {
        return 選んだ設備 == null || 設備.割り当てられる設備(工程コード, 予定.設備()).含む(選んだ設備);
    }
}
