package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;

/**
 * 訂正の指示。
 * 黒伝がなければ、打ち消しだけ。
 */
public record 訂正の指示(仕訳ID 元, 訂正の日付 日付, 訂正理由 理由, 訂正要求ID 要求, Optional<仕訳の内容> 黒伝) {

    public 訂正の指示 {
        if (黒伝.filter(内容 -> !内容.日付().equals(日付.起票日())).isPresent()) {
            throw new 業務ルール違反("黒伝の日付は、赤伝と同じにしてください。");
        }
    }
}
