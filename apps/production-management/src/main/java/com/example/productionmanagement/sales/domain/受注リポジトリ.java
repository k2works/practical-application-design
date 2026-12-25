package com.example.productionmanagement.sales.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 受注リポジトリ。 */
@Repository
public interface 受注リポジトリ {

    受注番号 受注番号を採番する(LocalDate 受注日);

    void 登録する(受注 受注);
}
