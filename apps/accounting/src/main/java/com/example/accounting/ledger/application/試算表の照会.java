package com.example.accounting.ledger.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.ledger.domain.合計残高試算表;
import com.example.accounting.ledger.domain.残高リポジトリ;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 試算表の照会。
 */
@Service
public class 試算表の照会 {

    private final 会計期間リポジトリ 期間の記録;
    private final 勘定科目リポジトリ 科目の記録;
    private final 残高リポジトリ 残高の記録;
    private final 下書きリポジトリ 下書きの記録;

    public 試算表の照会(会計期間リポジトリ 期間の記録, 勘定科目リポジトリ 科目の記録,
            残高リポジトリ 残高の記録, 下書きリポジトリ 下書きの記録) {
        this.期間の記録 = 期間の記録;
        this.科目の記録 = 科目の記録;
        this.残高の記録 = 残高の記録;
        this.下書きの記録 = 下書きの記録;
    }

    @Transactional(readOnly = true)
    public 会計期間の一覧 選べる期間() {
        return 期間の記録.すべての期間();
    }

    @Transactional(readOnly = true)
    public 試算表の照会結果 照会する(照会する期間 期間) {
        合計残高試算表 試算表 = 合計残高試算表.作る(
                科目の記録.すべての科目(), 残高の記録.期間より前の増減(期間), 残高の記録.期間の増減(期間));
        return new 試算表の照会結果(試算表, 下書きの記録.下書きの件数(期間.範囲()));
    }
}
