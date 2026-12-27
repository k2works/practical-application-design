package com.example.accounting.journal.domain;

import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 確定仕訳リポジトリ。
 */
@Repository
public interface 確定仕訳リポジトリ {

    /** 会計期間を押さえる前に、仕訳の日付だけを調べる。 */
    Optional<起票日> 仕訳の日付(仕訳ID 番号);

    Optional<確定仕訳> 確定した仕訳(仕訳ID 番号);

    /** 確定した仕訳を入力した人。 */
    Optional<操作者> 入力者(仕訳ID 番号);

    /**
     * 下書きを確定に変える。
     *
     * @throws 確定要求の重複 同じ要求で、ほかの仕訳を確定していたとき
     */
    void 確定を残す(確定仕訳 仕訳);
}
