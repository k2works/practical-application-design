package com.example.accounting.ledger.application;

import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.総勘定元帳;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 帳簿の出力。
 * 帳簿を持ち出すたびに、誰が何を出力したかを残す（NFR-S-23）。記録できなければ、出力しない。
 */
@Service
public class 帳簿の出力 {

    private final 試算表の照会 試算表;
    private final 総勘定元帳の照会 元帳;
    private final 監査ログ 監査;

    public 帳簿の出力(試算表の照会 試算表, 総勘定元帳の照会 元帳, 監査ログ 監査) {
        this.試算表 = 試算表;
        this.元帳 = 元帳;
        this.監査 = 監査;
    }

    @Transactional
    public 試算表の照会結果 合計残高試算表(照会する期間 期間, 操作者 操作者) {
        試算表の照会結果 結果 = 試算表.照会する(期間);
        残す(操作者, "合計残高試算表", 表記(期間));
        return 結果;
    }

    @Transactional
    public 総勘定元帳 総勘定元帳(照会する期間 期間, 元帳の条件 条件, 操作者 操作者) {
        総勘定元帳 結果 = 元帳.照会する(期間, 条件);
        String 取引先 = 条件.内訳().取引先().map(コード -> " 取引先=" + コード.値()).orElse("");
        String 製品 = 条件.内訳().製品().map(コード -> " 製品=" + コード.値()).orElse("");
        残す(操作者, "総勘定元帳", 条件.科目().値() + " " + 表記(期間) + 取引先 + 製品);
        return 結果;
    }

    private static String 表記(照会する期間 期間) {
        return 期間.範囲().開始日() + "～" + 期間.範囲().終了日();
    }

    private void 残す(操作者 操作者, String 帳票, String 指定) {
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.出力, new 監査の対象(帳票, 指定)));
    }
}
