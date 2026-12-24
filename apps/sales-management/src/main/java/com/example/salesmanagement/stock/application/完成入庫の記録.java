package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.在庫ロット;
import com.example.salesmanagement.stock.domain.完成入庫;
import com.example.salesmanagement.stock.domain.完成入庫の申込み;
import com.example.salesmanagement.stock.domain.完成入庫リポジトリ;
import com.example.salesmanagement.stock.domain.完成入庫の控え;
import com.example.salesmanagement.stock.domain.製造使用の明細の一覧;
import com.example.salesmanagement.stock.domain.完成入庫番号;
import com.example.salesmanagement.stock.domain.期限;
import com.example.salesmanagement.stock.domain.製造使用の明細;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 補充入庫（完成入庫）を記録する（US-31）。完成入庫・製品ロット・製造入庫と製造使用の履歴・監査を、1 つの取引で残す。
 */
@Service
public class 完成入庫の記録 {

    private final 完成入庫の検査 検査;
    private final 完成入庫リポジトリ 完成入庫一覧;
    private final Clock 時計;
    private final 監査の記録 監査;

    public 完成入庫の記録(完成入庫の検査 検査, 完成入庫リポジトリ 完成入庫一覧, Clock 時計, 監査の記録 監査) {
        this.検査 = 検査;
        this.完成入庫一覧 = 完成入庫一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    @Transactional
    public 完成入庫の控え 記録する(完成入庫の入力 入力) {
        LocalDate 今日 = LocalDate.now(時計);
        入荷できる商品 商品 = 検査.確かめる(入力);
        完成入庫番号 番号 = 完成入庫一覧.完成入庫番号を採番する(今日);
        // 採番の行ロックを取ったあとで見るので、同時に同じ識別子が届いても、後の入力は先の取引の終わりを待って、これを見る（ADR-020）。
        var 記録済み = 完成入庫一覧.識別子で探す(入力.識別子());
        if (記録済み.isPresent()) {
            return 記録済み.get();
        }
        完成入庫 完成 = 完成入庫.受け付ける(番号, 申込み(入力), 今日);
        List<製造使用の明細> 使った原料 = 検査.原料を計画する(入力.原料());
        在庫ロット ロット = 完成.製品ロットにする(ロット番号(入力, 今日), new 保管場所(入力.保管場所コード()), 商品.温度帯());
        完成入庫一覧.記録する(完成, ロット, 使った原料, LocalDateTime.now(時計));
        監査.記録する(監査操作.登録, new 記録の対象("完成入庫データ", 完成.番号().値()),
                "完成入庫: " + 商品.名称() + " " + 完成.数量() + "、使った原料 " + 使った原料.size() + " ロット");
        return new 完成入庫の控え(完成.番号(), ロット.ロット番号(), new 製造使用の明細の一覧(使った原料));
    }

    private ロット番号 ロット番号(完成入庫の入力 入力, LocalDate 今日) {
        String 入力値 = 入力.ロット番号();
        return 入力値 == null || 入力値.isBlank() ? 完成入庫一覧.ロット番号を採番する(今日) : new ロット番号(入力値.trim());
    }

    private static 完成入庫の申込み 申込み(完成入庫の入力 入力) {
        期限 期限 = 入力.期限() == null ? null : new 期限(入力.期限());
        return new 完成入庫の申込み(入力.商品コード(), 入力.数量(), 期限, 入力.原料(), 入力.識別子());
    }
}
