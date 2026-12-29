package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import com.example.accounting.master.domain.BSPL区分;
import com.example.accounting.period.domain.会計期間;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首残高の照会。
 * 入力できる科目は、仕訳に使える貸借対照表の科目。
 */
@Service
public class 期首残高の照会 {

    private final 期首残高の状況 状況;
    private final 仕訳に使う科目の照会 使う科目;
    private final 確定仕訳リポジトリ 確定の記録先;

    public 期首残高の照会(期首残高の状況 状況, 仕訳に使う科目の照会 使う科目, 確定仕訳リポジトリ 確定の記録先) {
        this.状況 = 状況;
        this.使う科目 = 使う科目;
        this.確定の記録先 = 確定の記録先;
    }

    @Transactional(readOnly = true)
    public 期首残高の画面の内容 見る() {
        Optional<会計期間> 最初 = 状況.最初の期間();
        return new 期首残高の画面の内容(
                最初.map(一つ -> 一つ.範囲().開始日()),
                最初.filter(会計期間::記帳できる).isPresent(),
                使う科目.選べる科目().値().stream()
                        .filter(一つ -> 一つ.分類().要素().bspl区分() == BSPL区分.BS)
                        .toList(),
                使う科目.選べる取引先().値(),
                状況.有効な仕訳().map(番号 -> 確定の記録先.確定した仕訳(番号).orElseThrow(仕訳の不在::new)));
    }
}
