package com.example.accounting.period.domain;

import com.example.accounting.shared.操作者;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 会計年度リポジトリ。
 */
@Repository
public interface 会計年度リポジトリ {

    会計年度の一覧 すべての年度();

    /**
     * 新しい年度を残す。
     *
     * @throws 会計年度の重複 同じ決算期の年度がすでにあるとき
     */
    void 新しい年度を残す(会計年度 年度, 操作者 操作者);
}
