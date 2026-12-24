package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.入荷;
import com.example.salesmanagement.stock.domain.入荷の申込み;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.在庫ロット;
import com.example.salesmanagement.stock.domain.期限;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 入荷を記録する（US-30）。入荷・在庫ロット・入庫の履歴・監査を、1 つの取引で残す。
 */
@Service
public class 入荷の記録 {

    private final 商品リポジトリ 商品一覧;
    private final 入荷リポジトリ 入荷一覧;
    private final Clock 時計;
    private final 監査の記録 監査;

    public 入荷の記録(商品リポジトリ 商品一覧, 入荷リポジトリ 入荷一覧, Clock 時計, 監査の記録 監査) {
        this.商品一覧 = 商品一覧;
        this.入荷一覧 = 入荷一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    @Transactional
    public 入荷の結果 記録する(入荷の入力 入力) {
        LocalDate 今日 = LocalDate.now(時計);
        入荷できる商品 商品 = 商品一覧.入荷できる商品を探す(入力.商品コード())
                .orElseThrow(() -> new 業務ルール違反("商品が無いか、在庫を管理しない商品は入荷できません"));
        保管場所 場所 = new 保管場所(入力.保管場所コード());
        if (!入荷一覧.保管場所がある(場所)) {
            throw new 業務ルール違反("保管場所を選んでください");
        }
        入荷 記録 = 入荷.受け付ける(入荷一覧.入荷番号を採番する(今日), 申込み(入力), 今日);
        Optional<在庫ロット> ロット = 記録.受入数量() == 0
                ? Optional.empty()
                : 記録.在庫ロットにする(ロット番号(入力, 今日), 場所, 商品.温度帯());
        入荷一覧.記録する(記録, ロット, LocalDateTime.now(時計));
        監査.記録する(監査操作.登録, new 記録の対象("入荷データ", 記録.番号().値()),
                "入荷: " + 商品.名称() + "、" + 記録.受領区分() + "（受入 " + 記録.受入数量() + " / 入荷 " + 記録.入荷数量() + "）");
        return new 入荷の結果(記録, ロット);
    }

    private ロット番号 ロット番号(入荷の入力 入力, LocalDate 今日) {
        String 入力値 = 入力.ロット番号();
        return 入力値 == null || 入力値.isBlank() ? 入荷一覧.ロット番号を採番する(今日) : new ロット番号(入力値.trim());
    }

    private static 入荷の申込み 申込み(入荷の入力 入力) {
        期限 期限 = 入力.期限() == null ? null : new 期限(入力.期限());
        return new 入荷の申込み(
                入力.仕入先コード(), 入力.商品コード(), 入力.入荷日(), 入力.入荷数量(), 入力.受入数量(), 期限, 入力.理由());
    }
}
