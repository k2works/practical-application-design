package com.example.accounting.ledger.application;

import com.example.accounting.ledger.domain.残高リポジトリ;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 締めの承認で、月次残高の月初と月末を確定する（データモデル 5.5.2）。 */
@Service
public class 残高の確定 {

    private final 残高リポジトリ 残高の記録;

    public 残高の確定(残高リポジトリ 残高の記録) {
        this.残高の記録 = 残高の記録;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void 確定する(会計期間ID 期間, 操作者 操作者) {
        残高の記録.残高を確定する(期間, 操作者);
    }
}
