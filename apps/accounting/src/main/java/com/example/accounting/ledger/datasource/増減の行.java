package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.残高の増減;
import java.math.BigDecimal;
import java.util.stream.Stream;

/**
 * 月次勘定科目残高に足す行。
 */
public record 増減の行(int year, int month, String accountCode, BigDecimal debit, BigDecimal credit) {

    static Stream<増減の行> 増減から作る(残高の増減 増減) {
        return 増減.科目ごと().値().stream().map(一つ -> new 増減の行(増減.期間().決算期().値(), 増減.期間().月度().値(),
                一つ.科目().値(), 一つ.借方().値(), 一つ.貸方().値()));
    }
}
