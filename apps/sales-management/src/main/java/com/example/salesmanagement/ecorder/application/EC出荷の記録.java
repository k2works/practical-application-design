package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC引当の行の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送方法;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EC 注文 1 件の出荷の記録（US-39）。配送番号を受け取り、持っている引当を出庫済にして、出荷を記録し、状態を出荷済にする。
 * 同じ注文への操作は、注文の排他で直列にし、鍵を取ったあとで状態を読み直す。1 つの取引で行う。
 * 監査には、注文番号だけを残す（配送番号・顧客の情報は残さない）。
 */
@Service
public class EC出荷の記録 {

    private static final String 対象表 = "EC注文データ";

    private final EC注文リポジトリ 注文一覧;
    private final 在庫の手配 手配;
    private final 配送の手配 配送;
    private final 監査の記録 監査;

    public EC出荷の記録(EC注文リポジトリ 注文一覧, 在庫の手配 手配, 配送の手配 配送, 監査の記録 監査) {
        this.注文一覧 = 注文一覧;
        this.手配 = 手配;
        this.配送 = 配送;
        this.監査 = 監査;
    }

    @Transactional
    public void 出荷する(EC注文番号 番号, 配送番号 配送番号) {
        注文一覧.押さえる(番号);
        EC注文 注文 = 注文一覧.探す(番号).orElseThrow(() -> new 業務ルール違反("EC 注文が見つかりません"));
        EC引当の行の一覧 行 = 手配.出荷の行(注文);
        配送方法 方法 = 配送.決める(行);
        EC売上の行の一覧 売上の行 = 手配.売上の行(注文);
        EC注文 出荷後 = 注文.出荷を記録する();
        手配.出庫する(番号);
        配送.出荷する(番号, 方法, 配送番号, 売上の行);
        注文一覧.状態を記録する(番号, 出荷後.状態());
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号.値()), "EC 注文の出荷を記録した");
    }
}
