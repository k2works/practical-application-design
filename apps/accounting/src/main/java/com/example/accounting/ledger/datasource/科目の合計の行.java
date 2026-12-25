package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.科目の増減;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.math.BigDecimal;

/**
 * 月次勘定科目残高を、科目ごとに合計した行。
 */
public record 科目の合計の行(String accountCode, BigDecimal debit, BigDecimal credit) {

    科目の増減 増減にする() {
        return new 科目の増減(new 勘定科目コード(accountCode), new 金額(debit), new 金額(credit));
    }
}
