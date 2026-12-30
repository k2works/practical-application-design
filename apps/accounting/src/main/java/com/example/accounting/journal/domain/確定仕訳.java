package com.example.accounting.journal.domain;

import com.example.accounting.shared.会計期間ID;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 確定仕訳。
 * 仕訳番号が付き、残高に入った仕訳。変更も削除もしない（ADR-002）。
 */
@AggregateRoot
public record 確定仕訳(
        @Identity 仕訳ID 番号, 仕訳番号 通し番号, 会計期間ID 期間, 仕訳の内容 内容, 確定の記録 確定, 仕訳の分類 分類) {

    /** 再送された要求が、この仕訳を確定した要求と同じか。 */
    public boolean この要求で確定した(確定要求ID 要求) {
        return 確定.要求().equals(要求);
    }
}
