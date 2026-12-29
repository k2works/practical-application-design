package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.保存要求の内容違い;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.期首残高ポリシー;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期首残高の登録。
 * 最初の会計期間の初日に、区分「期首残高」の仕訳を 1 件確定する（US-06）。
 */
@Service
public class 期首残高の登録 {

    private final 期首残高の状況 状況;
    private final 勘定科目リポジトリ 科目の記録;
    private final 確定仕訳リポジトリ 確定の記録先;
    private final 期首残高の記帳 記帳;

    public 期首残高の登録(期首残高の状況 状況, 勘定科目リポジトリ 科目の記録,
            確定仕訳リポジトリ 確定の記録先, 期首残高の記帳 記帳) {
        this.状況 = 状況;
        this.科目の記録 = 科目の記録;
        this.確定の記録先 = 確定の記録先;
        this.記帳 = 記帳;
    }

    /**
     * 期首残高を確定する。同じ要求の再送には、記録した仕訳を返す。
     *
     * @throws 業務ルール違反 貸借が一致しない、貸借対照表でない科目がある、登録済みのとき
     */
    @Transactional
    public 確定仕訳 登録する(保存要求ID 要求, 仕訳明細の集まり 明細, 操作者 操作者) {
        起票日 日付 = 状況.起票日を押さえる();
        Optional<確定仕訳> 記録済み = 状況.要求で探す(要求)
                .map(番号 -> 確定の記録先.確定した仕訳(番号).orElseThrow(仕訳の不在::new));
        if (記録済み.isPresent()) {
            return 同じ内容の(記録済み.get(), 明細);
        }
        状況.未登録を確かめる();
        new 期首残高ポリシー(科目の記録.すべての科目()).確かめる(明細);
        return 記帳.記帳する(要求, new 仕訳の内容(日付, new 摘要("期首残高"), 明細), 操作者);
    }

    private static 確定仕訳 同じ内容の(確定仕訳 記録済み, 仕訳明細の集まり 明細) {
        if (!記録済み.内容().明細().equals(明細)) {
            throw new 保存要求の内容違い();
        }
        return 記録済み;
    }
}
