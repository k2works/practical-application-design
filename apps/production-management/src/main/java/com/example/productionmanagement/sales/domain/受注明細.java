package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** 受注明細。納期は、登録したときに決めた値を持ち続ける。 */
@Entity
public record 受注明細(
        @Identity 受注明細番号 番号, 製品コード 製品コード, 受注数量 数量, LocalDate 納期, int 納品先番号, 受注明細状態 状態) {

    boolean 計画していない() {
        return 状態 == 受注明細状態.受注済;
    }

    /** ロットを作ったときに進める。 */
    public 受注明細 計画済にする() {
        if (!計画していない()) {
            throw new 業務ルール違反("この受注明細は、すでに計画されています");
        }
        return new 受注明細(番号, 製品コード, 数量, 納期, 納品先番号, 受注明細状態.計画済);
    }
}
