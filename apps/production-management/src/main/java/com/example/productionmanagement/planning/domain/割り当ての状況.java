package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの受注明細の、在庫を引き当てた数、ロットで作っている数、どちらも割り当てていない数。 */
@ValueObject
public record 割り当ての状況(int 引当数, int 計画中の数, int 待ちの数) {
}
