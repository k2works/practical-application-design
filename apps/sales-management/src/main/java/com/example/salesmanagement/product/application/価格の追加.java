package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.販売条件の履歴;
import com.example.salesmanagement.product.domain.販路別販売条件;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.販路;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品に価格を追加する（US-02）。前の価格を閉じる、重なりと過去の日付を断る規則はドメインが持つ。
 */
@Service
public class 価格の追加 {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;
    private final 監査の記録 監査;

    public 価格の追加(商品リポジトリ 商品一覧, Clock 時計, 監査の記録 監査) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    @Transactional
    public void 追加する(商品コード 商品コード, 販路 販路, 単価 単価, LocalDate 適用開始日) {
        商品 商品 = 商品一覧.商品コードで探す(商品コード)
                .orElseThrow(() -> new 業務ルール違反("商品が見つかりません: " + 商品コード.値()));
        販売条件の履歴 変更後 = 商品.販売条件().追加(new 販路別販売条件(販路, 単価, 適用開始日), LocalDate.now(時計));
        商品一覧.販売条件を保存する(商品コード, 商品.販売条件(), 変更後);
        監査.記録する(監査操作.価格変更, new 記録の対象("販路別販売単価", 商品コード.値()),
                販路 + ": " + 単価.金額().円() + " 円（" + 適用開始日 + " から）");
    }
}
