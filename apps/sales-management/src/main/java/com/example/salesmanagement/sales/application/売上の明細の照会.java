package com.example.salesmanagement.sales.application;

import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.日別の売上;
import com.example.salesmanagement.sales.domain.日別の売上の一覧;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.商品区分の照会;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.販路;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/** 期間の売上を、売上日・商品ごとの明細で返す（CSV の元）。出力は監査へ残す（備考に個人情報は書かない）。 */
@Service
public class 売上の明細の照会 {

    private final 売上リポジトリ 売上一覧;
    private final 商品区分の照会 区分;
    private final 監査の記録 監査;

    public 売上の明細の照会(売上リポジトリ 売上一覧, 商品区分の照会 区分, 監査の記録 監査) {
        this.売上一覧 = 売上一覧;
        this.区分 = 区分;
        this.監査 = 監査;
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public 日別の売上の一覧 照会する(集計期間 期間) {
        監査.記録する(監査操作.閲覧, new 記録の対象("売上データ", 期間.開始() + "〜" + 期間.終了()), "売上の明細を CSV で出力");
        区分の控え 控え = new 区分の控え(区分);
        return new 日別の売上の一覧(売上一覧.日別の実績(販路.直営小売, 期間).stream()
                .map(日別 -> new 日別の売上(日別.日(), 控え.商品の売上にする(日別.実績())))
                .toList());
    }
}
