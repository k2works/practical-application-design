package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 1 つのロットの製品の在庫。棚卸で在庫が減ったときだけ、引当済数が在庫の数を超える。 */
@AggregateRoot
public record 製品在庫(@Identity 在庫の鍵 鍵, int 在庫数, int 引当済数) {

    public 製品在庫 {
        if (引当済数 < 0 || 在庫数 < 0) {
            throw new IllegalArgumentException("在庫数と引当済数は、0 以上です");
        }
    }

    /** まだどの受注にも割り当てていない数。 */
    public int 未引当数() {
        return 在庫数 - 引当済数;
    }

    /** 検査に合格した数を加える。 */
    public 製品在庫 計上する(int 数) {
        if (数 <= 0) {
            throw new 業務ルール違反("在庫に計上できる数は、1 個以上です");
        }
        return new 製品在庫(鍵, 在庫数 + 数, 引当済数);
    }

    public 製品在庫 引き当てる(int 数) {
        if (数 <= 0 || 数 > 未引当数()) {
            throw new 業務ルール違反("引き当てられる数は、1〜" + 未引当数() + " 個です");
        }
        return new 製品在庫(鍵, 在庫数, 引当済数 + 数);
    }

    /** 引き当てた分を、割り当てていない在庫に戻す。 */
    public 製品在庫 引当を解く(int 数) {
        if (数 <= 0 || 数 > 引当済数) {
            throw new 業務ルール違反("取り消せる引当は、1〜" + 引当済数 + " 個です");
        }
        return new 製品在庫(鍵, 在庫数, 引当済数 - 数);
    }

    /** 引き当てた分を出荷する。在庫と引当済を、同じ数だけ減らす。 */
    public 製品在庫 出荷する(int 数) {
        if (数 <= 0 || 数 > 引当済数) {
            throw new 業務ルール違反("出荷できる数は、1〜" + 引当済数 + " 個です");
        }
        if (数 > 在庫数) {
            throw new 業務ルール違反("在庫は " + 在庫数 + " 個です。引当を見直してください");
        }
        return new 製品在庫(鍵, 在庫数 - 数, 引当済数 - 数);
    }
}
