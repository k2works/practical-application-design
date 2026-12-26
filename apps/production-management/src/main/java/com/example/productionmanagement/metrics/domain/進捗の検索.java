package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 進捗ボードのための、参照だけの窓口。 */
@Repository
public interface 進捗の検索 {

    /** 取消していないロットの、対象週の終わりまでに予定した工程。 */
    工程の進捗一覧 探す(進捗の条件 条件);

    工程実績日報 日報(LocalDate 日);

    絞り込みの候補一覧 設備の候補();
}
