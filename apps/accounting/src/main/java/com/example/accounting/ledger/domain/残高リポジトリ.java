package com.example.accounting.ledger.domain;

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
}
