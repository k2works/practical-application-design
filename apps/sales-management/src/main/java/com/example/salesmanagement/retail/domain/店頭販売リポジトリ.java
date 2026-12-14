package com.example.salesmanagement.retail.domain;

/**
 * 店頭販売の記録。
 */
@FunctionalInterface
public interface 店頭販売リポジトリ {

    void 登録する(店頭販売 店頭販売);
}
