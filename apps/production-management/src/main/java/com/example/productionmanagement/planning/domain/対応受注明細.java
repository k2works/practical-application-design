package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットが応える受注明細と、そのために充てる数。分割と合算は Bolt 8 で足す。 */
@ValueObject
public record 対応受注明細(受注明細番号 番号, int 対応数量) {
}
