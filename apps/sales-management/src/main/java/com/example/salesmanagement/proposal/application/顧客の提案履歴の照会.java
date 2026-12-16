package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.提案リポジトリ;
import com.example.salesmanagement.proposal.domain.提案の概要の一覧;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Service;

/** 顧客の提案履歴を、新しい順に返す（US-09、16）。開いたことは、顧客番号だけを対象に、閲覧として監査へ残す。 */
@Service
public class 顧客の提案履歴の照会 {

    private static final int 履歴の件数 = 20;

    private final 提案リポジトリ 提案一覧;
    private final 監査の記録 監査;

    public 顧客の提案履歴の照会(提案リポジトリ 提案一覧, 監査の記録 監査) {
        this.提案一覧 = 提案一覧;
        this.監査 = 監査;
    }

    public 提案の概要の一覧 照会する(顧客番号 顧客) {
        提案の概要の一覧 履歴 = 提案一覧.顧客の提案(顧客, 履歴の件数);
        監査.記録する(監査操作.閲覧, new 記録の対象("提案履歴データ", 顧客.値()), "顧客の提案履歴を表示");
        return 履歴;
    }
}
