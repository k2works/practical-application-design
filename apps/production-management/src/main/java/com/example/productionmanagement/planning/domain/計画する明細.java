package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細番号;
import org.jmolecules.ddd.annotation.ValueObject;

/** これからロットで作る受注明細と、作る数。作る数に、在庫を引き当てた分は入らない。 */
@ValueObject
public record 計画する明細(受注明細番号 番号, 製品コード 製品, int 作る数) {
}
