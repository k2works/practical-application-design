package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.jmolecules.ddd.annotation.Repository;

/** 提案の記録先。書くのは追記だけ。 */
@Repository
public interface 提案リポジトリ {

    /** 同じ記録要求 ID で記録済みの提案。二重送信を同じ提案として返すため。 */
    Optional<提案番号> 要求の提案(UUID 記録要求ID);

    /** 提案と、商品と、最初の反応を追記する。 */
    void 記録する(提案履歴 提案, UUID 記録要求ID);

    boolean 存在する(提案番号 番号);

    /**
     * 反応を追記する。連番は、その提案の次の番号。別の要求と同時に追記されて連番が取れなければ業務ルール違反。
     * 同じ追記要求 ID がすでに入っていたら、何も足さずに false を返す（同時の再送でも同じ）。
     */
    boolean 反応を追記する(提案番号 番号, 反応の記録 記録, LocalDateTime 日時, UUID 追記要求ID);

    /** 商品を含む提案の、現在の反応（追記の最後）の件数。顧客は問わない。 */
    反応の件数 商品への反応(商品コード 商品);

    /** 新しい順に、最大で件数。 */
    提案の概要の一覧 顧客の提案(顧客番号 顧客, int 件数);
}
