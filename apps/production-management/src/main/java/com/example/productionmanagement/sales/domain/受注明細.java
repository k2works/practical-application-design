package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.inventory.domain.引当の残り;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** 受注明細。納期は、登録したときに決めた値を持ち続ける。 */
@Entity
public record 受注明細(
        @Identity 受注明細番号 番号, 製品コード 製品コード, 受注数量 数量, LocalDate 納期, int 納品先番号, 受注明細状態 状態) {

    /** 在庫の割り当てを待っているか。ロットで作る受注明細は、待っていない。 */
    public boolean 計画していない() {
        return 状態 == 受注明細状態.受注済;
    }

    /** ロットを作ったときに進める。 */
    public 受注明細 計画済にする() {
        if (!計画していない()) {
            throw new 業務ルール違反("この受注明細は、すでに計画されています");
        }
        return 状態を変える(受注明細状態.計画済);
    }

    /** まだ在庫を割り当てていない数。納品すると引当数は 0 に戻るが、もう割り当てない。 */
    public int 引当の残り(int 引当数) {
        return 状態 == 受注明細状態.納品済 ? 0 : 数量.値() - 引当数;
    }

    /** 人が在庫を引き当てられるのは、まだロットを作っていない受注明細だけ。 */
    public void 引き当てられることを確かめる() {
        if (状態 == 受注明細状態.計画済) {
            throw new 業務ルール違反(番号.表記() + " は、ロットで作る受注明細なので、在庫を引き当てられません");
        }
        if (!計画していない()) {
            throw new 登録済み(番号.表記() + " は、すでに在庫を引き当てています");
        }
    }

    /** 出荷を指示する前の引当を、すべて取り消す。 */
    public 受注明細 引当を取り消す() {
        if (状態 == 受注明細状態.計画済) {
            throw new 業務ルール違反("残りをロットで作っている受注明細の引当は、取り消せません");
        }
        if (状態 == 受注明細状態.出荷指示済 || 状態 == 受注明細状態.納品済) {
            throw new 業務ルール違反("出荷を指示した受注明細の引当は、取り消せません");
        }
        return 状態を変える(受注明細状態.受注済);
    }

    /** 全量に在庫が割り当たったら進める。一部だけのときは、状態を変えない。 */
    public 受注明細 引当を反映する(int 引当数) {
        return 引当の残り(引当数) > 0 ? this : 状態を変える(受注明細状態.引当済);
    }

    public 受注明細 出荷指示済にする() {
        if (状態 == 受注明細状態.出荷指示済) {
            throw new 登録済み("この受注明細は、すでに出荷を指示しています");
        }
        if (状態 != 受注明細状態.引当済) {
            throw new 業務ルール違反("引当済でない受注明細は、出荷を指示できません");
        }
        return 状態を変える(受注明細状態.出荷指示済);
    }

    public 受注明細 納品済にする() {
        if (状態 == 受注明細状態.納品済) {
            throw new 登録済み("この受注明細は、すでに納品を登録しています");
        }
        if (状態 != 受注明細状態.出荷指示済) {
            throw new 業務ルール違反("出荷を指示していない受注明細は、納品を登録できません");
        }
        return 状態を変える(受注明細状態.納品済);
    }

    private 受注明細 状態を変える(受注明細状態 次の状態) {
        return new 受注明細(番号, 製品コード, 数量, 納期, 納品先番号, 次の状態);
    }
}
