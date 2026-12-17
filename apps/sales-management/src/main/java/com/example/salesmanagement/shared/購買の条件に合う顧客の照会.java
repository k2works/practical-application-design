package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 購買の条件に合う顧客の窓口。販売の記録は retail が持つので、案内の抽出（proposal）が知るのはこの口だけ（ADR-017）。
 * 条件の数だけ問い合わせず、1 回の照会で取る。
 */
@Service
@FunctionalInterface
public interface 購買の条件に合う顧客の照会 {

    /**
     * 条件にすべて合う顧客（最終消費者）と、その購買の実績（最終購入日・来店回数）。
     * 取り消した販売は、購入にも来店にも数えない。顧客番号の順。
     */
    購買の実績の集まり 照会する(購買の条件 条件);
}
