package com.example.productionmanagement.metrics.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 受注一覧のための、参照だけの窓口。受注、計画、実績、在庫、出荷をまとめて読む。 */
@Repository
public interface 受注状況の検索 {

    受注状況一覧 探す(受注の条件 条件);

    Optional<受注状況> 読む(受注明細番号 番号);

    工程の状況一覧 工程の状況(受注明細番号 番号);

    絞り込みの候補一覧 顧客の候補();

    絞り込みの候補一覧 製品の候補();
}
