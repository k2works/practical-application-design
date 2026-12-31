package com.example.accounting.security.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 残った監査ログを読む。追記は 監査ログ が行い、変更と削除はしない。 */
@Repository
public interface 監査の記録の台帳 {

    /** 新しい順に、指定した位置から件数まで。 */
    監査の一覧 探す(監査の検索条件 条件, int 読み飛ばす件数, int 件数);

    /** 新しい順に、条件に合うすべて。 */
    監査の一覧 すべて探す(監査の検索条件 条件);

    int 数える(監査の検索条件 条件);

    Optional<監査の一件> 番号で探す(int 番号);
}
