package com.example.accounting.period.domain;

import com.example.accounting.shared.操作者;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 会計期間リポジトリ。
 */
@Repository
public interface 会計期間リポジトリ {

    会計期間の一覧 すべての期間();

    Optional<会計期間> 日付を含む期間(LocalDate 日付);

    /** 読んだ期間を、トランザクションが終わるまでほかから変えられないようにする。 */
    Optional<会計期間> 日付を含む期間を押さえる(LocalDate 日付);

    void 新しい期間を残す(会計期間の一覧 期間, 操作者 操作者);
}
