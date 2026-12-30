package com.example.accounting.ledger.domain;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 科目の増減。
 * 1 つの勘定科目に足す、借方と貸方の額。
 */
@ValueObject
public record 科目の増減(勘定科目コード 科目, 金額 借方, 金額 貸方) {

    科目の増減 足す(科目の増減 相手) {
        return new 科目の増減(科目, 借方.足す(相手.借方), 貸方.足す(相手.貸方));
    }

    static 科目の増減 なし(勘定科目コード 科目) {
        return new 科目の増減(科目, 金額.円(0), 金額.円(0));
    }

    /** 指定した側を正にした、借方と貸方の差。 */
    public 金額 差し引き(貸借区分 正の側) {
        return 正の側 == 貸借区分.借方 ? 借方.引く(貸方) : 貸方.引く(借方);
    }

    boolean 動きがない() {
        return 借方.ゼロである() && 貸方.ゼロである();
    }
}
