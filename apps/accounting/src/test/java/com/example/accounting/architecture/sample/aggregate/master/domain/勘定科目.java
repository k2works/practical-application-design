package com.example.accounting.architecture.sample.aggregate.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class 勘定科目 {
    @Identity
    public String コード;
}
