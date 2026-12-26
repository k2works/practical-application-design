package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.Service;

/** ロットで作る数が減った後に、受注明細の状態を数え直す。ほかのコンテキストからは、この型で頼む。 */
@Service
@FunctionalInterface
public interface 受注明細の数え直し {

    void 数え直す(対応受注明細一覧 対応);
}
