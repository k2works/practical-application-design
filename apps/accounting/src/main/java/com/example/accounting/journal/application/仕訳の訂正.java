package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳の訂正。
 * 確定した仕訳は変えずに、打ち消しの仕訳と、正しい内容の仕訳を足す（US-11）。
 * 赤伝と黒伝の記帳、訂正の関係、監査を、1 つのトランザクションで残す。
 */
@Service
public class 仕訳の訂正 {

    private final 訂正の対象 対象;
    private final 確定の検査 検査;
    private final 訂正の記帳 記帳;
    private final 訂正の反映 反映;

    public 仕訳の訂正(訂正の対象 対象, 確定の検査 検査, 訂正の記帳 記帳, 訂正の反映 反映) {
        this.対象 = 対象;
        this.検査 = 検査;
        this.記帳 = 記帳;
        this.反映 = 反映;
    }

    /**
     * 仕訳、会計期間の順に押さえる。科目が使えなくなっていても、記帳したとおりに打ち消せる。
     */
    @Transactional
    public 仕訳訂正 訂正する(訂正の指示 指示, 操作者 操作者) {
        対象.押さえる(指示.元());
        Optional<仕訳訂正> 記録済み = 対象.再送(指示);
        if (記録済み.isPresent()) {
            return 記録済み.get();
        }
        確定仕訳 元 = 対象.訂正できる仕訳(指示.元());
        指示.日付().確かめる(元.内容().日付());
        会計期間ID 期間 = 指示.日付().起票日().属する期間(検査.期間を押さえる(指示.日付().起票日()));
        確定仕訳 赤伝 = 記帳.赤伝を記帳する(反映.新しい赤伝にする(指示, 期間), 操作者);
        Optional<確定仕訳> 黒伝 = 指示.黒伝().map(内容 -> 記帳.黒伝を記帳する(内容, 指示.元(), 操作者));
        return 反映.残す(指示, 元, 赤伝, 黒伝);
    }
}
