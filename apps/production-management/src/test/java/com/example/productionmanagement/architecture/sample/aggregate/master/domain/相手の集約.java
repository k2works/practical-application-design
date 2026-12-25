package com.example.productionmanagement.architecture.sample.aggregate.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class 相手の集約 {
    @Identity
    public String 番号;
}
