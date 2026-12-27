package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;

/**
 * 元帳の SQL に渡す条件。絞らない取引先と製品は null にする。
 */
public record 元帳の抽出条件(
        int year, int first, int last, String accountCode, String partnerCode, String productCode) {

    static 元帳の抽出条件 条件から作る(照会する期間 期間, 元帳の条件 条件) {
        return new 元帳の抽出条件(期間.年度().値(), 期間.最初().値(), 期間.最後().値(), 条件.科目().値(),
                条件.内訳().取引先().map(取引先コード::値).orElse(null),
                条件.内訳().製品().map(製品コード::値).orElse(null));
    }
}
