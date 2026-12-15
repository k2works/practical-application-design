package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 店頭販売の記録。
 */
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "保存の口は、ドメインが業務の言葉で宣言する。")
@Repository
public interface 店頭販売リポジトリ {

    店頭販売の記録先 登録する(店頭販売 店頭販売);

    Optional<記録した販売> 探す(UUID 確定要求ID);

    /** 指定した日時以降に確定した販売に含まれる件数を、商品ごとに数える。 */
    販売回数 販売回数を数える(LocalDateTime 以降);
}
