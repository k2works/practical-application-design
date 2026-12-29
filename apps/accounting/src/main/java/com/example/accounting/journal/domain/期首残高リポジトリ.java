package com.example.accounting.journal.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 期首残高リポジトリ。
 * 期首残高は、区分「期首残高」の確定した仕訳として持つ。
 */
@Repository
public interface 期首残高リポジトリ {

    /** 打ち消していない期首残高の仕訳。 */
    Optional<仕訳ID> 有効な仕訳();

    /** この要求で登録した期首残高の仕訳。 */
    Optional<仕訳ID> 要求で探す(保存要求ID 要求);

    boolean 期首残高である(仕訳ID 番号);

    /** 下書きを、期首残高の区分にする。 */
    void 期首残高の下書きにする(仕訳ID 番号);
}
