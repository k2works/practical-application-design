package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応の一覧;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品区分の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EC 商品と自社の商品の対応を登録し、それで全明細がそろった保留の注文を取込済にする（US-36）。
 * まだ対応の無い商品が残る注文は、保留のまま。商品コードの実在は、共有の窓口で確かめる（product は直接参照しない）。
 */
@Service
public class EC商品対応の登録 {

    private static final String 対象表 = "EC注文データ";

    private final EC商品対応リポジトリ 対応表;
    private final EC注文リポジトリ 注文一覧;
    private final 商品区分の照会 商品の照会;
    private final 監査の記録 監査;

    public EC商品対応の登録(
            EC商品対応リポジトリ 対応表, EC注文リポジトリ 注文一覧, 商品区分の照会 商品の照会, 監査の記録 監査) {
        this.対応表 = 対応表;
        this.商品の照会 = 商品の照会;
        this.注文一覧 = 注文一覧;
        this.監査 = 監査;
    }

    /** 取込済にした注文の数を返す。 */
    @Transactional
    public int 登録する(EC商品コード EC商品, 商品コード 商品) {
        if (商品の照会.区分(商品).isEmpty()) {
            throw new 業務ルール違反("商品が見つかりません。商品コードを確かめてください");
        }
        注文一覧.対応表との整合を押さえる();
        対応表.対応を登録する(EC商品, 商品);
        EC商品対応の一覧 対応 = 対応表.現在の対応();
        return (int) 注文一覧.保留の注文の番号().番号().filter(番号 -> 取り込めたら進める(番号, 対応)).count();
    }

    private boolean 取り込めたら進める(EC注文番号 番号, EC商品対応の一覧 対応) {
        注文一覧.押さえる(番号);
        EC注文 注文 = 注文一覧.探す(番号).orElseThrow();
        if (注文.状態() != EC注文の状態.保留 || !対応.すべて対応する(注文.内容().明細())) {
            return false;
        }
        注文一覧.状態を記録する(番号, 注文.対応を適用する(対応).状態());
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号.値()), "対応表の登録で、保留の注文を取り込んだ");
        return true;
    }
}
