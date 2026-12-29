package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 資材の発注。 */
@AggregateRoot
public record 資材発注(@Identity 発注番号 番号, 発注の内容 内容, 発注の進み 進み, int 版) {

    /** 入った量を足した状態を返す。発注した量より多く届いても、そのまま記録する。 */
    public 発注の状態 入荷後の状態(発注数量 入荷) {
        if (!進み.状態().入荷を待つ()) {
            throw new 業務ルール違反("この発注は、入荷を受け付けられません");
        }
        boolean そろった = 進み.入荷済().add(入荷.値()).compareTo(内容.数量().値()) >= 0;
        return そろった ? 発注の状態.入荷完了 : 発注の状態.一部入荷;
    }
}
