package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.操作者;

/**
 * 期首残高の受け手。
 * 期首残高の仕訳を、確定と同じトランザクションで受け取る。月の増減ではなく、月初の残高になる。
 */
@FunctionalInterface
public interface 期首残高の受け手 {

    void 期首残高を受け取る(確定仕訳 仕訳, 操作者 操作者);
}
