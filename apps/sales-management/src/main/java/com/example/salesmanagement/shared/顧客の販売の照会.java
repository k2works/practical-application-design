package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 販売がその顧客のものかの窓口。販売の記録は retail が持つので、提案のコンテキストが知るのはこの口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 顧客の販売の照会 {

    boolean 顧客の販売である(String 店頭販売番号, 顧客番号 顧客);
}
