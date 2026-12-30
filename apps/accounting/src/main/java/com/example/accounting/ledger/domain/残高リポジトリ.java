package com.example.accounting.ledger.domain;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 残高リポジトリ。
 */
@Repository
public interface 残高リポジトリ {

    科目の増減の一覧 期間の増減(照会する期間 期間);

    /** 同じ会計年度の、期間が始まる前の増減。年度の月初残高を含む。 */
    科目の増減の一覧 期間より前の増減(照会する期間 期間);

    void 増減を足す(残高の増減 増減, 操作者 操作者);

    /** 借方と貸方の合計には入れず、その月の月初残高に足す。 */
    void 月初残高に足す(残高の増減 増減, 操作者 操作者);

    /**
     * その月の月初と月末の残高を書く。月初は、同じ年度の前の月の月末残高。
     * 前の月に残高があって動きのない科目も、行を作って繰り越す。
     */
    void 残高を確定する(会計期間ID 期間, 操作者 操作者);
}
