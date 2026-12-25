package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳確定ポリシー;
import com.example.accounting.journal.domain.判定結果;
import com.example.accounting.journal.domain.確定仕訳;
import java.math.BigDecimal;
import java.util.List;

/**
 * 下書きの応答。
 * サーバーが数えた合計と差額、確定できるかの判断を返す。差額は、借方が多ければ正になる。
 */
public record 下書きの応答(
        int id, String status, String journalNumber,
        BigDecimal debitTotal, BigDecimal creditTotal, BigDecimal difference,
        boolean confirmable, List<String> reasons) {

    private static final 仕訳確定ポリシー ポリシー = new 仕訳確定ポリシー();

    public 下書きの応答 {
        reasons = List.copyOf(reasons);
    }

    static 下書きの応答 下書きから作る(下書き仕訳 下書き) {
        仕訳明細の集まり 明細 = 下書き.内容().明細();
        判定結果 判定 = ポリシー.判定する(下書き.内容());
        return new 下書きの応答(下書き.番号().値(), "下書き", null, 明細.借方の合計().値(), 明細.貸方の合計().値(),
                明細.差額().値().値(), 判定.確定できる(), 判定.理由());
    }

    /** 保存の再送が、確定した後に届いたときの応答。 */
    下書きの応答 確定済みにする(確定仕訳 仕訳) {
        return new 下書きの応答(id, "確定", 仕訳.通し番号().値(), debitTotal, creditTotal, difference, false, List.of());
    }
}
