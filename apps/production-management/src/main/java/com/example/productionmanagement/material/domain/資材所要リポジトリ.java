package com.example.productionmanagement.material.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 所要の計算の元を調べる。 */
@Repository
public interface 資材所要リポジトリ {

    /** 指示済と仕掛のロットの、まだ終わっていない数から求める。予定日がない工程は、指定した週に入れる。 */
    所要一覧 所要(LocalDate 今週);

    /** 資材コードごとの在庫の数。 */
    在庫一覧 在庫();

    発注残一覧 発注残();
}
