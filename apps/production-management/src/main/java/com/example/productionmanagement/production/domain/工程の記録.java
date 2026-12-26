package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.planning.domain.ロット番号;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットの工程に付けた記録。着手か完了。 */
@ValueObject
public sealed interface 工程の記録 permits 工程実績, 工程の着手 {

    ロット番号 ロット();

    int 工順();
}
