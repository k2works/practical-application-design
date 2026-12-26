package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 指標のための、参照だけの窓口。 */
@Repository
@FunctionalInterface
public interface 納品の検索 {

    納品した明細一覧 探す(指標の期間 期間, String 顧客コード);
}
