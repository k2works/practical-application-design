package com.example.accounting.architecture.sample.valid.journal.domain;

import com.example.accounting.architecture.sample.valid.shared.金額;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class 仕訳 {
    @Identity
    public String 番号;
    public 金額 金額;
}
