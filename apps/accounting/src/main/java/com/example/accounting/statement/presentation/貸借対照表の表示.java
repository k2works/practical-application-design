package com.example.accounting.statement.presentation;

import com.example.accounting.statement.application.貸借対照表の照会結果;
import com.example.accounting.statement.domain.貸借対照表;
import com.example.accounting.statement.domain.貸借対照表の部;
import java.time.LocalDate;
import java.util.List;

/**
 * 貸借対照表の表示。財務諸表のマイナスは「△」で表す。
 */
public record 貸借対照表の表示(
        String asOf,
        LocalDate from,
        boolean provisional,
        List<部の表示> parts,
        String liabilitiesAndEquity,
        boolean balanced) {

    public 貸借対照表の表示 {
        parts = List.copyOf(parts);
    }

    /** 資産、負債、純資産の部。 */
    public record 部の表示(String name, List<行の表示> rows, String total) {

        public 部の表示 {
            rows = List.copyOf(rows);
        }

        static 部の表示 部から作る(String 名称, 貸借対照表の部 部) {
            return new 部の表示(名称, 部.行().stream().map(行の表示::行から作る).toList(), 行の表示.金額を表す(部.合計()));
        }
    }

    static 貸借対照表の表示 結果から作る(貸借対照表の照会結果 結果, LocalDate 末日) {
        貸借対照表 表 = 結果.表();
        return new 貸借対照表の表示(
                "%d 年 %d 月 %d 日現在".formatted(末日.getYear(), 末日.getMonthValue(), 末日.getDayOfMonth()), 結果.期首(), 結果.暫定(),
                List.of(部の表示.部から作る("資産", 表.資産の部()), 部の表示.部から作る("負債", 表.負債の部()),
                        部の表示.部から作る("純資産", 表.純資産の部())),
                行の表示.金額を表す(表.負債と純資産の合計()), 表.貸借が一致する());
    }
}
