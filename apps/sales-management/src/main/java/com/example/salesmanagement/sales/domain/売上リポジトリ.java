package com.example.salesmanagement.sales.domain;

/**
 * 売上の記録。
 */
@FunctionalInterface
public interface 売上リポジトリ {

    void 計上する(売上 売上);
}
