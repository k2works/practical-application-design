package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 需要計画の確定の依頼。版と予測数は、画面を開いたときのもの。 */
@ValueObject
public record 確定の依頼(製品コード 製品, LocalDate 月, int 数量, int 版, int 予測数) {
}
