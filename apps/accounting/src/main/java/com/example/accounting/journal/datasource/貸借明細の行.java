package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import java.util.stream.Stream;

/**
 * 仕訳貸借明細の行。
 */
public record 貸借明細の行(int line, String side, String accountCode, BigDecimal amount, String taxCode) {

    static Stream<貸借明細の行> 明細から作る(仕訳明細 明細) {
        return 明細.貸借明細().map(片側 -> new 貸借明細の行(明細.番号().値(), 片側.側().name(),
                片側.科目().値(), 片側.金額().値().値(), 片側.税区分().値()));
    }

    行番号 番号() {
        return new 行番号(line);
    }

    仕訳貸借明細 貸借明細にする() {
        return new 仕訳貸借明細(貸借区分.valueOf(side), new 勘定科目コード(accountCode),
                new 仕訳金額(new 金額(amount)), new 税区分コード(taxCode));
    }
}
