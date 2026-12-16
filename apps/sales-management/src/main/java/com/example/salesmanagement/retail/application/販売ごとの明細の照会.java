package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.販売ごとの明細の一覧;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期間の販売を、販売・明細の行ごとに返す（CSV の元）。出力は監査へ残す（備考に個人情報は書かない）。
 * 上限の行数を超える期間は断る。
 */
@Service
public class 販売ごとの明細の照会 {

    private final 店頭販売リポジトリ 販売一覧;
    private final 監査の記録 監査;

    public 販売ごとの明細の照会(店頭販売リポジトリ 販売一覧, 監査の記録 監査) {
        this.販売一覧 = 販売一覧;
        this.監査 = 監査;
    }

    @Transactional
    public 販売ごとの明細の一覧 照会する(集計期間 期間) {
        監査.記録する(監査操作.閲覧, new 記録の対象("店頭販売データ", 期間.開始() + "〜" + 期間.終了()),
                "販売ごとの明細を CSV で出力");
        販売ごとの明細の一覧 明細 = 販売一覧.期間の明細(期間);
        if (明細.上限を超えた()) {
            throw new 業務ルール違反(String.format("出力する行が %,d 行を超えます。期間を狭めてください", 販売ごとの明細の一覧.最大行数));
        }
        return 明細;
    }
}
