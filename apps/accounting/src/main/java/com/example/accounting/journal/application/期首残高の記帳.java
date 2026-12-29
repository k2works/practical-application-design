package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.期首残高リポジトリ;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首残高の記帳。
 * ふつうの仕訳と同じように確かめて保存し、期首残高の区分にして確定する。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 期首残高の記帳 {

    private final 下書きの登録 登録;
    private final 期首残高リポジトリ 期首の記録;
    private final 確定の記帳 記帳;

    public 期首残高の記帳(下書きの登録 登録, 期首残高リポジトリ 期首の記録, 確定の記帳 記帳) {
        this.登録 = 登録;
        this.期首の記録 = 期首の記録;
        this.記帳 = 記帳;
    }

    public 確定仕訳 記帳する(保存要求ID 要求, 仕訳の内容 内容, 操作者 操作者) {
        下書き仕訳 下書き = 登録.登録する(要求, 内容, 操作者).下書き();
        期首の記録.期首残高の下書きにする(下書き.番号());
        return 記帳.期首残高を記帳する(下書き, new 確定要求ID(要求.値()), 操作者);
    }
}
