package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 在庫と段取時間の推移の、参照だけの窓口。 */
@Repository
public interface 推移の検索 {

    /** 製品ごとの、月末の未引当数。 */
    推移の点一覧 月末の在庫(推移の月 月);

    /** 設備と製品ごとの、段取時間の平均（分）。 */
    推移の点一覧 段取時間(推移の月 月);
}
