package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 顧客の購買履歴の窓口。販売の記録は retail が持つので、顧客のコンテキストが知るのはこの口だけ（ADR-015）。
 */
@Service
public interface 購買履歴の照会 {

    /** 新しい順に、最大で件数の行。 */
    購買履歴 照会する(顧客番号 顧客番号, int 件数);

    /**
     * 取り消していない購買が 1 件もない顧客（初回）か。取り消した販売は、来店にも購買にも数えない。
     * 履歴は直近の件数で切るので、履歴からは決めず、別に問い合わせる。
     */
    boolean 初回である(顧客番号 顧客番号);
}
