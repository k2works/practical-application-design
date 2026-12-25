package com.example.productionmanagement.architecture.sample.aggregate.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class 直接持つ集約 {
    @Identity
    public String 番号;
    public 相手の集約 相手;
}
