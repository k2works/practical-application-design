package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットが応える受注明細と、そのために充てる数。 */
@ValueObject
public record 対応受注明細(受注明細番号 番号, int 対応数量) {

    /** 在庫もロットも割り当てていない数を超えて、充てない。 */
    public void 充てられることを確かめる(int 割り当て待ちの数) {
        if (割り当て待ちの数 == 0) {
            throw new 業務ルール違反("この受注明細は、すでに計画されています");
        }
        if (対応数量 > 割り当て待ちの数) {
            throw new 業務ルール違反(番号.表記() + " に充てる数は、割り当て待ちの " + 割り当て待ちの数 + " 個までにしてください");
        }
    }
}
