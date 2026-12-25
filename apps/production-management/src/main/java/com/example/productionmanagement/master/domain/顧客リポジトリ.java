package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 顧客リポジトリ。 */
@FunctionalInterface
@Repository
public interface 顧客リポジトリ {

    顧客一覧 顧客の一覧(発注方式 方式);
}
