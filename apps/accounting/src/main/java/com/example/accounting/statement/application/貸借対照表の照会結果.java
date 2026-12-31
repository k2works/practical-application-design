package com.example.accounting.statement.application;

import com.example.accounting.statement.domain.貸借対照表;
import java.time.LocalDate;
import java.util.List;

/**
 * 貸借対照表の照会結果。
 * 締めていない月の数字は、暫定として示す。
 */
public record 貸借対照表の照会結果(貸借対照表 表, LocalDate 期首, boolean 暫定,
        List<比較の列<貸借対照表>> 比較) {

    public 貸借対照表の照会結果 {
        比較 = List.copyOf(比較);
    }
}
