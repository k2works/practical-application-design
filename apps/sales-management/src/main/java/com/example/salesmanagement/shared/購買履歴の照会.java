package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客の購買履歴の窓口。販売の記録は retail が持つので、顧客のコンテキストが知るのはこの口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 購買履歴の照会 {

    /** 新しい順に、最大で件数の行。 */
    購買履歴 照会する(顧客番号 顧客番号, int 件数);
}
