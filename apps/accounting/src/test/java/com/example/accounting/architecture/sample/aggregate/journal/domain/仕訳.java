package com.example.accounting.architecture.sample.aggregate.journal.domain;

import com.example.accounting.architecture.sample.aggregate.master.domain.勘定科目;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class 仕訳 {
    @Identity
    public String 番号;
    public 勘定科目 科目;
}
