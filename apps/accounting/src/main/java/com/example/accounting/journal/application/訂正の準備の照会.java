package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 訂正の準備の照会。
 * 訂正できない仕訳は、入力を始める前に断る。
 */
@Service
public class 訂正の準備の照会 {

    private final 訂正の対象 対象;
    private final 会計期間リポジトリ 期間の記録;
    private final Clock clock;

    public 訂正の準備の照会(訂正の対象 対象, 会計期間リポジトリ 期間の記録, Clock clock) {
        this.対象 = 対象;
        this.期間の記録 = 期間の記録;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 訂正の準備 準備する(仕訳ID 番号) {
        確定仕訳 元 = 対象.訂正できる仕訳(番号);
        訂正の日付 日付 = 訂正の日付.既定(期間の記録.すべての期間(), LocalDate.now(clock))
                .orElseThrow(() -> new 業務ルール違反("記帳できる会計期間がないため、訂正できません。"));
        return new 訂正の準備(元, 日付);
    }
}
