package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Component;

/**
 * 構成商品の温度帯が変わったら、それを今の版に詰めているギフトセットの温度帯も合わせる（IT20 の D2）。
 */
@Component
class ギフトセットの温度帯の追随 {

    private final 商品リポジトリ 商品一覧;
    private final 監査の記録 監査;

    ギフトセットの温度帯の追随(商品リポジトリ 商品一覧, 監査の記録 監査) {
        this.商品一覧 = 商品一覧;
        this.監査 = 監査;
    }

    void 追随する(商品コード 構成商品コード) {
        商品一覧.この商品を詰めるギフトセットを探す(構成商品コード).forEach(this::合わせる);
    }

    private void 合わせる(商品コード ギフト商品コード) {
        // 同じセットの別の構成商品が同時に変わっても、後の操作が前の結果を読めるようにする
        商品一覧.押さえる(ギフト商品コード);
        商品 ギフト = 商品一覧.商品コードで探す(ギフト商品コード).orElseThrow();
        温度帯 構成の温度帯 = 商品一覧.今の構成を探す(ギフト商品コード).orElseThrow().内訳().明細().stream()
                .map(明細 -> 商品一覧.商品コードで探す(明細.構成商品コード()).orElseThrow().内容().扱い().温度帯())
                .reduce(温度帯::厳しい方)
                .orElseThrow();
        商品 変更後 = ギフト.温度帯を構成に合わせる(構成の温度帯);
        if (!変更後.equals(ギフト)) {
            商品一覧.更新する(ギフト, 変更後);
            監査.記録する(監査操作.更新, new 記録の対象("商品マスタ", ギフト商品コード.値()),
                    "構成商品の変更で温度帯を " + 構成の温度帯 + " にしました");
        }
    }
}
