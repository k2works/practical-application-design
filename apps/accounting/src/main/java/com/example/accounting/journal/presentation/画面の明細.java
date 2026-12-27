package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import java.util.List;

/**
 * 画面の明細。
 * 修正と複製で、画面の行に入れる値。
 */
public record 画面の明細(
        String side, String accountCode, String amount, String taxCode, String partnerCode, String productCode) {

    static List<画面の明細> 内容から作る(仕訳の内容 内容) {
        return 内容.明細().値().stream().flatMap(仕訳明細::貸借明細).map(画面の明細::貸借明細から作る).toList();
    }

    private static 画面の明細 貸借明細から作る(仕訳貸借明細 明細) {
        return new 画面の明細(明細.側().name(), 明細.科目().値(), 明細.金額().値().値().toPlainString(),
                明細.税区分().値(), 明細.内訳().取引先().map(取引先コード::値).orElse(""),
                明細.内訳().製品().map(製品コード::値).orElse(""));
    }
}
