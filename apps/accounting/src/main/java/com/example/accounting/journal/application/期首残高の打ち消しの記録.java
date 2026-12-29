package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.期首残高リポジトリ;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首残高の打ち消しの記録。
 * 打ち消す元の仕訳と、赤伝の下書き。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 期首残高の打ち消しの記録 {

    private final 下書きリポジトリ 下書きの記録;
    private final 期首残高リポジトリ 期首の記録;
    private final 確定仕訳リポジトリ 確定の記録先;

    public 期首残高の打ち消しの記録(
            下書きリポジトリ 下書きの記録, 期首残高リポジトリ 期首の記録, 確定仕訳リポジトリ 確定の記録先) {
        this.下書きの記録 = 下書きの記録;
        this.期首の記録 = 期首の記録;
        this.確定の記録先 = 確定の記録先;
    }

    public 下書き仕訳 期首残高の下書きにする(仕訳ID 番号) {
        期首の記録.期首残高の下書きにする(番号);
        return 下書きの記録.確定前の下書き(番号).orElseThrow(仕訳の不在::new);
    }

    public 確定仕訳 確定した仕訳(仕訳ID 番号) {
        return 確定の記録先.確定した仕訳(番号).orElseThrow(仕訳の不在::new);
    }
}
