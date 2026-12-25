package com.example.accounting.period.domain;

import com.example.accounting.shared.会計期間ID;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 会計期間。
 * 月次の締めの単位。締めは期間ごとに行うので、会計年度とは別に持つ。
 */
@AggregateRoot
public record 会計期間(@Identity 会計期間ID 番号, 期間 範囲, 会計期間状態 状態) {

    public boolean 記帳できる() {
        return 状態 == 会計期間状態.記帳可;
    }
}
