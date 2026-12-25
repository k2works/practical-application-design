package com.example.accounting.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 税区分リポジトリ。
 */
@Repository
@FunctionalInterface
public interface 税区分リポジトリ {

    税区分の一覧 有効な税区分();
}
