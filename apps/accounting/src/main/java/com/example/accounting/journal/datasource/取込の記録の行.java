package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.取込の記録;
import com.example.accounting.journal.domain.取込状態;
import com.example.accounting.journal.domain.取込種別;
import com.example.accounting.journal.domain.取込番号;
import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 取り込みの記録の検索の 1 行。 */
public record 取込の記録の行(String number, String kind, String fileName, LocalDateTime at, int count,
        BigDecimal total, String status, String operator, int posted) {

    取込の記録 記録にする() {
        return new 取込の記録(new 取込番号(number), 取込種別.valueOf(kind), fileName, at, count, 金額.円(total.longValueExact()),
                取込状態.valueOf(status), operator, posted);
    }
}
