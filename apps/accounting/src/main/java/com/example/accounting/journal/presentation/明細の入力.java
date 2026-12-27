package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.明細の誤り;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

/**
 * 明細の入力。
 * 画面の 1 行。借方か貸方の片側。
 */
public record 明細の入力(
        String side, String accountCode, BigDecimal amount, String taxCode, String partnerCode, String productCode) {

    /** これより長い小数や指数は、円に直す計算が重くなるので、計算の前に断る。 */
    private static final int 読み取る桁の上限 = 20;

    static 明細の入力 空() {
        return new 明細の入力(null, null, null, null, null, null);
    }

    仕訳明細 明細にする(行番号 番号) {
        try {
            return 仕訳明細.片側(番号, new 仕訳貸借明細(側を読む(), 科目を読む(), 金額を読む(), new 税区分コード(taxCode), 内訳を読む()));
        } catch (業務ルール違反 e) {
            throw new 明細の誤り(番号, e.getMessage(), e);
        }
    }

    /** 空の指定は、なしにする。 */
    private 内訳 内訳を読む() {
        return new 内訳(指定(partnerCode).map(取引先コード::new), 指定(productCode).map(製品コード::new));
    }

    private static Optional<String> 指定(String 値) {
        return Optional.ofNullable(値).filter(文 -> !文.isBlank());
    }

    private 貸借区分 側を読む() {
        return Arrays.stream(貸借区分.values())
                .filter(区分 -> 区分.name().equals(side))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("貸借を選んでください。"));
    }

    private 勘定科目コード 科目を読む() {
        if (accountCode == null || accountCode.isBlank()) {
            throw new 業務ルール違反("勘定科目を選んでください。");
        }
        return new 勘定科目コード(accountCode);
    }

    private 仕訳金額 金額を読む() {
        if (amount == null) {
            throw new 業務ルール違反("金額を、数字だけで入力してください（円単位の整数）。");
        }
        if (Math.abs((long) amount.scale()) > 読み取る桁の上限) {
            throw new 業務ルール違反("金額は円単位の整数で入力してください。");
        }
        return new 仕訳金額(new 金額(amount));
    }
}
