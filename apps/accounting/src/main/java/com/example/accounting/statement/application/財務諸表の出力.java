package com.example.accounting.statement.application;

import com.example.accounting.ledger.application.試算表の照会;
import com.example.accounting.ledger.domain.合計残高試算表;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 財務諸表の出力。
 * 印刷や PDF で持ち出すたびに、誰が何を出力したかを残す（NFR-S-23）。記録できなければ、出力しない。
 */
@Service
public class 財務諸表の出力 {

    private final 監査ログ 監査;
    private final 財務諸表の照会 照会;
    private final 試算表の照会 試算表;

    public 財務諸表の出力(監査ログ 監査, 財務諸表の照会 照会, 試算表の照会 試算表) {
        this.監査 = 監査;
        this.照会 = 照会;
        this.試算表 = 試算表;
    }

    /** 期首から末日の月までの、科目別の合計と残高。合計残高試算表と同じ数字にする。 */
    @Transactional
    public 科目別の残高 科目別の残高を出す(LocalDate 末日, 操作者 操作者) {
        照会する期間 期間 = 照会する期間.期首から(試算表.選べる期間(), 末日);
        合計残高試算表 残高 = 試算表.照会する(期間).試算表();
        残す("科目別残高CSV", 末日.toString(), 操作者);
        return new 科目別の残高(期間, 残高);
    }

    @Transactional
    public 貸借対照表の照会結果 貸借対照表を出す(LocalDate 末日, 操作者 操作者) {
        貸借対照表の照会結果 結果 = 照会.貸借対照表を作る(末日, List.of());
        残す("貸借対照表CSV", 末日.toString(), 操作者);
        return 結果;
    }

    @Transactional
    public 損益計算書の照会結果 損益計算書を出す(LocalDate 末日, 集計の範囲 範囲, 操作者 操作者) {
        損益計算書の照会結果 結果 = 照会.損益計算書を作る(末日, 範囲, List.of());
        残す("損益計算書CSV", 末日 + " " + 範囲.name(), 操作者);
        return 結果;
    }

    @Transactional
    public void 印刷を残す(String 帳票, String 指定, 操作者 操作者) {
        残す(帳票, 指定, 操作者);
    }

    private void 残す(String 帳票, String 指定, 操作者 操作者) {
        監査.残す(監査の記録.操作だけ(操作者, 監査操作.出力, new 監査の対象(帳票, 指定)));
    }
}
