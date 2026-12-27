package com.example.accounting.ledger.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 元帳の参照。
 */
@Repository
public interface 元帳の参照 {

    /** 同じ会計年度の、期間が始まる前の増減。 */
    科目の増減 期間より前の増減(照会する期間 期間, 元帳の条件 条件);

    /** 確定した仕訳の明細を、起票日、仕訳番号の順に返す。 */
    元帳の動きの一覧 期間の動き(照会する期間 期間, 元帳の条件 条件);
}
