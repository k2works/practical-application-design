package com.example.accounting.ledger.application;

import com.example.accounting.journal.application.確定仕訳の受け手;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.ledger.domain.残高の増減;
import com.example.accounting.ledger.domain.残高リポジトリ;
import com.example.accounting.shared.操作者;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 残高の更新。
 * 仕訳の確定と同じトランザクションで、月次の残高に足す。
 */
@Service
public class 残高の更新 implements 確定仕訳の受け手 {

    private final 残高リポジトリ 残高の記録;

    public 残高の更新(残高リポジトリ 残高の記録) {
        this.残高の記録 = 残高の記録;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void 受け取る(確定仕訳 仕訳, 操作者 操作者) {
        残高の記録.増減を足す(残高の増減.仕訳から求める(仕訳), 操作者);
    }
}
