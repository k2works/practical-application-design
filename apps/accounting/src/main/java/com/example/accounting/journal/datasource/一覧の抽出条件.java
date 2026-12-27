package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳の状態;
import com.example.accounting.journal.domain.仕訳区分;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 一覧の SQL に渡す条件。絞らない項目は null にする。
 */
public record 一覧の抽出条件(
        LocalDate from, LocalDate to, boolean drafts, String status, String category, String pattern,
        String accountCode, String partnerCode, String productCode, BigDecimal min, BigDecimal max) {

    static 一覧の抽出条件 条件から作る(一覧の条件 条件) {
        return new 一覧の抽出条件(
                条件.期間().開始日().orElse(null), 条件.期間().終了日().orElse(null), 条件.期間().下書きは期間を問わない(),
                条件.仕訳().状態().map(仕訳の状態::name).orElse(null), 条件.仕訳().区分().map(仕訳区分::name).orElse(null),
                部分一致(条件.仕訳().摘要()), 条件.明細().科目().map(勘定科目コード::値).orElse(null),
                条件.明細().内訳().取引先().map(取引先コード::値).orElse(null),
                条件.明細().内訳().製品().map(製品コード::値).orElse(null),
                条件.金額().下限().map(金額::値).orElse(null), 条件.金額().上限().map(金額::値).orElse(null));
    }

    /** 入力した % と _ は、そのままの文字として探す。 */
    private static String 部分一致(String 摘要) {
        return 摘要.isEmpty() ? null : "%" + 摘要.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
