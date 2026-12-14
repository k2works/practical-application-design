package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 売上の記録。
 */
@FunctionalInterface
@Repository
public interface 売上リポジトリ {

    void 計上する(売上 売上);
}
