package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 販売がその顧客のものかの窓口。販売の記録は retail が持つので、提案のコンテキストが知るのはこの口だけ（ADR-015）。
 */
@Service
public interface 顧客の販売の照会 {

    /** その顧客の販売にある商品。顧客の販売でなければ、空。販売の直後に提案を始めるとき、商品を事前に入れる。 */
    商品コードの一覧 販売の商品(String 店頭販売番号, 顧客番号 顧客);

    boolean 顧客の販売である(String 店頭販売番号, 顧客番号 顧客);
}
