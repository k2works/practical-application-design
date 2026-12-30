package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.期首残高リポジトリ;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.shared.操作者;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首残高の記帳。
 * ふつうの仕訳と同じように確かめて保存し、期首残高の区分にして確定する。登録し直すときは、先に今の仕訳を打ち消す。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 期首残高の記帳 {

    private final 下書きの登録 登録;
    private final 下書きリポジトリ 下書きの記録;
    private final 期首残高リポジトリ 期首の記録;
    private final 確定の記帳 記帳;

    private final 期首残高の打ち消し 打ち消し;

    public 期首残高の記帳(下書きの登録 登録, 期首残高リポジトリ 期首の記録, 確定の記帳 記帳,
            期首残高の打ち消し 打ち消し, 下書きリポジトリ 下書きの記録) {
        this.下書きの記録 = 下書きの記録;
        this.打ち消し = 打ち消し;
        this.登録 = 登録;
        this.期首の記録 = 期首の記録;
        this.記帳 = 記帳;
    }

    public 確定仕訳 記帳する(期首残高の指示 指示, 会計期間 最初, 操作者 操作者) {
        指示.打ち消す仕訳().ifPresent(元 -> 打ち消し.打ち消す(指示, 元, 最初, 操作者));
        仕訳の内容 内容 = new 仕訳の内容(new 起票日(最初.範囲().開始日()), new 摘要("期首残高"), 指示.明細());
        下書き仕訳 下書き = 登録.登録する(指示.要求(), 内容, 操作者).下書き();
        期首の記録.期首残高の下書きにする(下書き.番号());
        下書き仕訳 期首 = 下書きの記録.確定前の下書き(下書き.番号()).orElseThrow(仕訳の不在::new);
        return 記帳.期首残高を記帳する(期首, new 確定要求ID(指示.要求().値()), 操作者);
    }
}
