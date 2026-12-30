package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 不良の記録のリポジトリ。 */
@Repository
public interface 不良リポジトリ {

    List<不良の残り> 記録を待つ検査();

    /** 同じ検査の記録が同時に進まないように押さえてから読む。 */
    Optional<不良の残り> 押さえて読む(検査番号 番号);

    boolean 記録済みの要求(確定要求ID 要求);

    void 記録する(不良 記録);

    List<不良の傾向> 傾向(LocalDate から);
}
