package com.example.accounting.statement.application;

import com.example.accounting.statement.domain.損益計算書;
import java.time.LocalDate;
import java.util.List;

/**
 * 損益計算書の照会結果。
 * 締めていない月の数字は、暫定として示す。
 */
public record 損益計算書の照会結果(損益計算書 表, LocalDate 開始日, boolean 暫定,
        List<比較の列<損益計算書>> 比較) {

    public 損益計算書の照会結果 {
        比較 = List.copyOf(比較);
    }
}
