package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.残高の増減;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import java.math.BigDecimal;
import java.util.stream.Stream;

/**
 * 月次勘定科目残高に足す行。
 */
public record 増減の行(
        int year, int month, String accountCode, String partnerCode, String productCode, BigDecimal debit,
        BigDecimal credit, int closing) {

    static Stream<増減の行> 増減から作る(残高の増減 増減) {
        return 増減.内訳ごと().値().stream().map(一つ -> new 増減の行(増減.期間().決算期().値(), 増減.期間().月度().値(),
                一つ.科目().値(), 一つ.内訳().取引先().map(取引先コード::値).orElse(""),
                一つ.内訳().製品().map(製品コード::値).orElse(""), 一つ.借方().値(), 一つ.貸方().値(),
                増減.決算仕訳() ? 1 : 0));
    }
}
