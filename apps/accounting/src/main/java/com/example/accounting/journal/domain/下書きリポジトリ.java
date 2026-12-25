package com.example.accounting.journal.domain;

import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 下書きリポジトリ。
 */
@Repository
public interface 下書きリポジトリ {

    Optional<下書き仕訳> 保存済みの下書き(保存要求ID 要求);

    Optional<下書き仕訳> 確定前の下書き(仕訳ID 番号);

    int 下書きの件数(期間 起票日の範囲);

    /**
     * 下書きを残し、番号を付けて返す。税率と控除割合は、この時点の税区分の値を残す。
     *
     * @throws 保存要求の重複 同じ保存要求の下書きが、先に残っていたとき
     */
    下書き仕訳 新しい下書きを残す(新しい下書き 下書き, 操作者 操作者);
}
