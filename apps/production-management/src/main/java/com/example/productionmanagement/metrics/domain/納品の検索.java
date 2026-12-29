package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 指標のための、参照だけの窓口。 */
@Repository
public interface 納品の検索 {

    納品した明細一覧 探す(指標の期間 期間, String 顧客コード);

    /** 納期が今日より前で、納品が済んでいない明細。納期の古い順。 */
    未納品の明細一覧 超過した未納品(LocalDate 今日, String 顧客コード);
}
