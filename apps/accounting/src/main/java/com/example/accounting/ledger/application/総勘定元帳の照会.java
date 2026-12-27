package com.example.accounting.ledger.application;

import com.example.accounting.ledger.domain.元帳の参照;
import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.総勘定元帳;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.業務ルール違反;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 総勘定元帳の照会（US-14）。
 */
@Service
public class 総勘定元帳の照会 {

    private final 会計期間リポジトリ 期間の記録;
    private final 勘定科目リポジトリ 科目の記録;
    private final 元帳の参照 参照;

    public 総勘定元帳の照会(会計期間リポジトリ 期間の記録, 勘定科目リポジトリ 科目の記録, 元帳の参照 参照) {
        this.期間の記録 = 期間の記録;
        this.科目の記録 = 科目の記録;
        this.参照 = 参照;
    }

    @Transactional(readOnly = true)
    public 会計期間の一覧 選べる期間() {
        return 期間の記録.すべての期間();
    }

    @Transactional(readOnly = true)
    public 総勘定元帳 照会する(照会する期間 期間, 元帳の条件 条件) {
        勘定科目 科目 = 科目の記録.すべての科目().探す(条件.科目())
                .orElseThrow(() -> new 業務ルール違反("勘定科目を選んでください。"));
        return 総勘定元帳.作る(科目, 参照.期間より前の増減(期間, 条件), 参照.期間の動き(期間, 条件));
    }
}
