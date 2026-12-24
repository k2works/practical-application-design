package com.example.salesmanagement.sales.application;

import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客の購入状況;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.販路;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期間の顧客紐づけ率と、前の期間の紐づけ、顧客別の購入実績の上位と 11 位以下を、同じ時点で読む（US-21）。閲覧は監査へ残す。
 * 備考には、上位の人数だけを書く。氏名・顧客番号は書かない（IT7 Q11）。氏名は、画面の層が窓口から引く（ADR-015）。
 */
@Service
public class 顧客別の購入状況の照会 {

    private final 売上リポジトリ 売上一覧;
    private final 監査の記録 監査;

    public 顧客別の購入状況の照会(売上リポジトリ 売上一覧, 監査の記録 監査) {
        this.売上一覧 = 売上一覧;
        this.監査 = 監査;
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public 顧客の購入状況 照会する(集計期間 期間) {
        顧客の購入状況 状況 = new 顧客の購入状況(売上一覧.顧客紐づけ(販路.直営小売, 期間),
                売上一覧.顧客紐づけ(販路.直営小売, 期間.前の期間()), 売上一覧.顧客別の上位(販路.直営小売, 期間),
                売上一覧.顧客別の十一位以下(販路.直営小売, 期間),
                売上一覧.表の顧客の内訳(販路.直営小売, 期間), 売上一覧.記録の開始日(販路.直営小売));

        監査.記録する(監査操作.閲覧, new 記録の対象("売上データ", 期間.開始() + "〜" + 期間.終了()),
                "顧客別の購入実績を表示（" + 状況.上位().人数() + " 人）");
        return 状況;
    }
}
