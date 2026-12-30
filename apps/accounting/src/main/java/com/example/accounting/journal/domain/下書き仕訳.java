package com.example.accounting.journal.domain;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 下書き仕訳。
 * 保存した、確定前の仕訳。残高には入らない。
 */
@AggregateRoot
public record 下書き仕訳(@Identity 仕訳ID 番号, 会計期間ID 期間, 仕訳の内容 内容, 操作者 入力者, 仕訳の分類 分類) {

    private static final 仕訳確定ポリシー ポリシー = new 仕訳確定ポリシー();

    /** 今の内容で確定できるか。 */
    public 判定結果 判定する() {
        return ポリシー.判定する(内容);
    }

    /**
     * 内容を変えずに確定する。
     *
     * @throws 確定できない仕訳 貸借の不一致など、確定の条件を満たさないとき
     */
    public 確定仕訳 確定する(仕訳番号 通し番号, 確定の記録 確定) {
        判定結果 判定 = 判定する();
        if (!判定.確定できる()) {
            throw new 確定できない仕訳(判定);
        }
        return new 確定仕訳(番号, 通し番号, 期間, 内容, 確定, 分類);
    }

    /** 再送された要求が、この下書きを保存した要求と同じか。 */
    public boolean 同じ入力である(仕訳の内容 ほかの内容, 操作者 ほかの入力者) {
        return 内容.equals(ほかの内容) && 入力者.equals(ほかの入力者);
    }
}
