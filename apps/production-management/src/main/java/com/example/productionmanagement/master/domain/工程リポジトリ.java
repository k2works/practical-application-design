package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 工程リポジトリ。 */
@FunctionalInterface
@Repository
public interface 工程リポジトリ {

    工程一覧 すべての工程();
}
