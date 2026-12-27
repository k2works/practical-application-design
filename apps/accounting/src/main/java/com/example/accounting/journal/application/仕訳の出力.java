package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.一覧の明細一覧;
import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳一覧の参照;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳の出力。
 * 検索の結果を持ち出すたびに、絞り込みを添えて残す（NFR-S-23）。記録できなければ、出力しない。
 */
@Service
public class 仕訳の出力 {

    private final 仕訳一覧の参照 参照;
    private final 監査ログ 監査;

    public 仕訳の出力(仕訳一覧の参照 参照, 監査ログ 監査) {
        this.参照 = 参照;
        this.監査 = 監査;
    }

    @Transactional
    public 一覧の明細一覧 出力する(一覧の条件 条件, String 指定, 操作者 操作者) {
        一覧の明細一覧 明細 = 参照.明細(条件);
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.出力, new 監査の対象("仕訳一覧", "検索結果", Optional.of(指定))));
        return 明細;
    }
}
