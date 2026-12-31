package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.period.domain.会計期間;
import java.util.List;
import java.util.Optional;

/**
 * 期首残高の画面の内容。
 * 最初の期間は、会計年度がなければ空。記帳できないときは、入力欄を出さない。
 */
public record 期首残高の画面の内容(
        Optional<会計期間> 最初の期間, List<勘定科目> 科目, List<取引先> 取引先の一覧,
        Optional<確定仕訳> 登録済み) {

    public 期首残高の画面の内容 {
        科目 = List.copyOf(科目);
        取引先の一覧 = List.copyOf(取引先の一覧);
    }
}
