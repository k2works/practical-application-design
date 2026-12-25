package com.example.accounting.architecture.sample.calculation.journal.domain;

import java.math.BigDecimal;

public class 仕訳 {
    public BigDecimal 合計(BigDecimal 借方, BigDecimal 貸方) {
        return 借方.add(貸方);
    }
}
