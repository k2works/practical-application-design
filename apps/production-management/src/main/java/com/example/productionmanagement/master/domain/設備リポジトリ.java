package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 設備リポジトリ。 */
@FunctionalInterface
@Repository
public interface 設備リポジトリ {

    設備一覧 すべての設備();
}
