package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 顧客が受注した製品を尋ねる。受注を持つ側が実装する。 */
@Repository
@FunctionalInterface
public interface 受注した製品の照会 {

    取引のある製品 受注した製品(顧客コード 顧客);
}
