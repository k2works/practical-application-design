package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案リポジトリ;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 過去の提案に、反応を追記する（US-16）。追記は新しい記録として残り、最後の追記が現在の反応になる。同じ追記要求 ID の再送は、追記済みとして何もしない。 */
@Service
public class 提案への反応の追記 {

    private final 提案リポジトリ 提案一覧;
    private final 提案の記録の道具 道具;

    public 提案への反応の追記(提案リポジトリ 提案一覧, 提案の記録の道具 道具) {
        this.提案一覧 = 提案一覧;
        this.道具 = 道具;
    }

    @Transactional
    public void 追記する(提案番号 番号, 反応の記録 記録, UUID 追記要求ID) {
        if (!提案一覧.存在する(番号)) {
            throw new 業務ルール違反("提案が見つかりません");
        }
        if (提案一覧.追記済み(追記要求ID)) {
            return;
        }
        提案一覧.反応を追記する(番号, 記録, 道具.今(), 追記要求ID);
        道具.記録した(監査操作.登録, new 記録の対象("提案反応データ", 番号.値()), "提案への反応を追記");
    }
}
