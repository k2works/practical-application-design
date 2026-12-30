package com.example.accounting.period.domain;

import com.example.accounting.shared.操作者;
import com.example.accounting.shared.会計期間ID;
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

    /** 読んだ期間を、トランザクションが終わるまでほかから変えられないようにする。 */
    Optional<会計期間> 番号の期間を押さえる(会計期間ID 番号);

    /** 最後に行った締めの操作。 */
    Optional<締めの操作> 最後の締めの操作(会計期間ID 番号);

    /** 締めの操作の履歴。古い順。 */
    締めの履歴 締めの操作の履歴(会計期間ID 番号);

    /** 最後に行った締めの操作の、履歴の番号。操作がなければ 0。 */
    int 最後の締めの操作の番号(会計期間ID 番号);

    /** 最後の締めの操作が差し戻しで、記帳可のままの期間。 */
    会計期間の一覧 差し戻されたままの期間();

    /** 期間の状態を変え、締めの履歴に操作を足す。 */
    void 締めを残す(会計期間 期間, 締めの操作 操作);

    void 新しい期間を残す(会計期間の一覧 期間, 操作者 操作者);
}
