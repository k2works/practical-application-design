package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 受信した EC 注文を取り込む（US-36）。同じ注文番号は 1 件だけ取り込み、再送は何もしない（冪等）。
 * 対応表に無い商品があれば、注文全体を保留にして取り込む。監査には、注文番号と状態だけを残す。
 */
@Service
public class EC注文の取込 {

    private static final String 対象表 = "EC注文データ";

    private final EC注文リポジトリ 注文一覧;
    private final EC商品対応リポジトリ 対応表;
    private final 監査の記録 監査;

    public EC注文の取込(EC注文リポジトリ 注文一覧, EC商品対応リポジトリ 対応表, 監査の記録 監査) {
        this.注文一覧 = 注文一覧;
        this.対応表 = 対応表;
        this.監査 = 監査;
    }

    @Transactional
    public 取込の結果 取り込む(EC注文番号 番号, EC注文の内容 内容) {
        注文一覧.対応表との整合を押さえる();
        注文一覧.押さえる(番号);
        EC注文 注文 = EC注文.取り込む(番号, 内容, 対応表.現在の対応());
        if (!注文一覧.取り込む(注文)) {
            return 取込の結果.受信済み;
        }
        監査.記録する(監査操作.登録, new 記録の対象(対象表, 番号.値()), "EC 注文を取り込んだ（" + 注文.状態() + "）");
        return 注文.状態() == EC注文の状態.保留 ? 取込の結果.保留 : 取込の結果.取込済;
    }
}
