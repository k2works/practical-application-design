package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細に割り当てた数。引当数は在庫、計画中の数はまだできていないロットで応える分。 */
@ValueObject
public record 割り当て済みの数(int 引当数, int 計画中の数) {
}
