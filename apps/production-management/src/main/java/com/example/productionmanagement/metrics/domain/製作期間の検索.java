package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 品質確認日が期間にある案件を探す。 */
@FunctionalInterface
@Repository
public interface 製作期間の検索 {

    製作の案件一覧 確認した案件(LocalDate から, LocalDate まで);
}
