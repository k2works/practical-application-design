package com.example.accounting.period.domain;

import com.example.accounting.shared.操作者;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 会計期間リポジトリ。
 */
@Repository
public interface 会計期間リポジトリ {

    会計期間の一覧 すべての期間();

    void 新しい期間を残す(会計期間の一覧 期間, 操作者 操作者);
}
