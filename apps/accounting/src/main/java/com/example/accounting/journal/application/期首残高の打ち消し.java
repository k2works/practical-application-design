package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳訂正リポジトリ;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首残高の打ち消し。
 * 登録し直すときに、今の期首残高を赤伝で打ち消す。黒伝は作らず、新しい期首残高を登録する。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 期首残高の打ち消し {

    private final 仕訳訂正リポジトリ 訂正の記録先;
    private final 期首残高の打ち消しの記録 記録;
    private final 確定の記帳 記帳;
    private final 訂正の反映 反映;

    public 期首残高の打ち消し(仕訳訂正リポジトリ 訂正の記録先, 期首残高の打ち消しの記録 記録, 確定の記帳 記帳, 訂正の反映 反映) {
        this.訂正の記録先 = 訂正の記録先;
        this.記録 = 記録;
        this.記帳 = 記帳;
        this.反映 = 反映;
    }

    public void 打ち消す(期首残高の指示 指示, 仕訳ID 元, 会計期間 最初, 操作者 操作者) {
        訂正の指示 訂正 = new 訂正の指示(元, new 訂正の日付(最初.範囲().開始日()),
                new 訂正理由("期首残高の登録し直し"), new 訂正要求ID(指示.要求().値()), Optional.empty());
        仕訳ID 番号 = 訂正の記録先.赤伝の下書きを残す(反映.新しい赤伝にする(訂正, 最初.番号()), 操作者);
        確定仕訳 赤伝 = 記帳.期首残高を記帳する(
                記録.期首残高の下書きにする(番号), new 確定要求ID(UUID.randomUUID().toString()), 操作者);
        反映.残す(訂正, 記録.確定した仕訳(元), 赤伝, Optional.empty());
    }
}
