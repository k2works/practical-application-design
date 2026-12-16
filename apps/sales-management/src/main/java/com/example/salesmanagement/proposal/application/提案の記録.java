package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.提案リポジトリ;
import com.example.salesmanagement.proposal.domain.提案履歴;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 来店客に提案した商品・調理法と反応を記録する（US-16）。同じ記録要求 ID の再送は、記録済みの提案を返す。
 * 監査の備考には、自由入力のメモを書かない。
 */
@Service
public class 提案の記録 {

    private static final String 採番コード = "PROPOSAL";

    private final 提案リポジトリ 提案一覧;
    private final 提案の依頼の確認 確認;
    private final 提案の記録の道具 道具;

    public 提案の記録(提案リポジトリ 提案一覧, 提案の依頼の確認 確認, 提案の記録の道具 道具) {
        this.提案一覧 = 提案一覧;
        this.確認 = 確認;
        this.道具 = 道具;
    }

    @Transactional
    public 提案番号 記録する(提案の依頼 依頼) {
        Optional<提案番号> 記録済み = 提案一覧.要求の提案(依頼.記録要求ID());
        if (記録済み.isPresent()) {
            return 記録済み.get();
        }
        確認.確かめる(依頼);
        LocalDateTime 今 = 道具.今();
        提案番号 番号 = new 提案番号(道具.発番する(採番コード, 今.toLocalDate()));
        try {
            提案一覧.記録する(
                    new 提案履歴(番号, 依頼.顧客(), 今, 道具.担当者コード(), 依頼.内容(), 依頼.最初の反応()),
                    依頼.記録要求ID());
        } catch (DuplicateKeyException 重複) {
            // 同じ記録要求が同時に届き、相手が先に記録した。この記録は取り消される。
            throw new 業務ルール違反("同じ提案が同時に送られました。履歴を確かめてください", 重複);
        }
        道具.記録した(監査操作.登録, new 記録の対象("提案履歴データ", 番号.値()), "提案を記録（顧客 " + 依頼.顧客().値() + "）");
        return 番号;
    }
}
