package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品を更新し、販売終了にする（US-03）。削除はしない。区分と販売単位は更新できない。
 */
@Service
public class 商品の更新 {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;
    private final 監査の記録 監査;
    private final ギフトセットの温度帯の追随 追随;

    public 商品の更新(商品リポジトリ 商品一覧, Clock 時計, 監査の記録 監査, ギフトセットの温度帯の追随 追随) {
        this.追随 = 追随;
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    @Transactional
    public 商品 更新する(商品コード 商品コード, 商品名 名称, 規格と原価 規格と原価, 温度帯 温度帯) {
        商品 変更前 = 探す(商品コード);
        商品 変更後 = 変更前.更新する(名称, 規格と原価, 温度帯);
        商品一覧.更新する(変更前, 変更後);
        監査.記録する(監査操作.更新, new 記録の対象("商品マスタ", 商品コード.値()), "商品名: " + 名称.名称());
        if (温度帯 != 変更前.内容().扱い().温度帯()) {
            追随.追随する(商品コード);
        }
        return 変更後;
    }

    @Transactional
    public 商品 販売終了にする(商品コード 商品コード, LocalDate 終了日) {
        商品 変更前 = 探す(商品コード);
        商品 変更後 = 変更前.販売終了にする(終了日, LocalDate.now(時計));
        商品一覧.更新する(変更前, 変更後);
        監査.記録する(監査操作.更新, new 記録の対象("商品マスタ", 商品コード.値()), "販売終了日: " + 終了日);
        return 変更後;
    }

    private 商品 探す(商品コード 商品コード) {
        return 商品一覧.商品コードで探す(商品コード)
                .orElseThrow(() -> new 業務ルール違反("商品が見つかりません: " + 商品コード.値()));
    }
}
