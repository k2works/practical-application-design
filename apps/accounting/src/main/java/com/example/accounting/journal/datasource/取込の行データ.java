package com.example.accounting.journal.datasource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 取込データに足す行。 */
public record 取込の行データ(String number, String kind, String fileName, String hash, LocalDateTime at, int count,
        BigDecimal total, String operator) {
}
