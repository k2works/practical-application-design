package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳一覧;
import com.example.accounting.journal.domain.仕訳一覧の参照;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳一覧の照会。
 * 下書きと確定した仕訳を、会計期間と状態で絞って見る（US-10）。
 */
@Service
public class 仕訳一覧の照会 {

    private final 仕訳一覧の参照 参照;
    private final 会計期間リポジトリ 期間の記録;

    public 仕訳一覧の照会(仕訳一覧の参照 参照, 会計期間リポジトリ 期間の記録) {
        this.参照 = 参照;
        this.期間の記録 = 期間の記録;
    }

    @Transactional(readOnly = true)
    public 仕訳一覧 一覧を見る(一覧の条件 条件) {
        return 参照.一覧(条件);
    }

    @Transactional(readOnly = true)
    public 会計期間の一覧 会計期間を見る() {
        return 期間の記録.すべての期間();
    }
}
