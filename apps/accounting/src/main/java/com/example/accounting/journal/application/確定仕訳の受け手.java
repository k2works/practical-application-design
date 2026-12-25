package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.操作者;

/**
 * 確定仕訳の受け手。
 * 確定と同じトランザクションで、確定した仕訳を受け取る。残高を持つ側が実装する（ADR-004）。
 */
@FunctionalInterface
public interface 確定仕訳の受け手 {

    void 受け取る(確定仕訳 仕訳, 操作者 操作者);
}
