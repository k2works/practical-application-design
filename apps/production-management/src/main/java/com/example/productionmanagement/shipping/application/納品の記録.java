package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.shipping.domain.出荷明細の実績;
import com.example.productionmanagement.shipping.domain.出荷明細の実績一覧;
import com.example.productionmanagement.inventory.domain.引当の残り;
import com.example.productionmanagement.inventory.domain.製品出庫;
import com.example.productionmanagement.inventory.domain.製品在庫;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷番号;
import com.example.productionmanagement.shipping.domain.納品;
import java.time.LocalDateTime;
import java.util.Comparator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 納品した数を製品在庫から払い出し、納品の日付と、登録した事実を残す。 */
@Service
public class 納品の記録 {

    private final 出荷リポジトリ 出荷の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;
    private final 監査の記録 監査;

    public 納品の記録(出荷リポジトリ 出荷の保管庫, 製品在庫リポジトリ 在庫の保管庫, 監査の記録 監査) {
        this.出荷の保管庫 = 出荷の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
        this.監査 = 監査;
    }

    /** 在庫は、いつもロットの番号の順に押さえて、互いに待ち合わないようにする。 */
    @Transactional
    public void 残す(出荷 出荷, 納品 納品, LocalDateTime 今) {
        出荷明細の実績一覧 実績 = 出荷.割り振り(納品.実績());
        出荷の保管庫.納品を記録する(納品, 実績);
        実績.値().stream()
                .filter(一つ -> 一つ.数() > 0)
                .sorted(Comparator.comparing(一つ -> 一つ.明細().引当().鍵().ロット().値()))
                .forEach(一つ -> 払い出す(出荷.番号(), 一つ, 今));
        監査.確定した(new 監査の対象("出荷データ", 出荷.番号().値()),
                "%s %d 個 納品".formatted(出荷.受注明細().表記(), 納品.実績().合計()));
    }

    private void 払い出す(出荷番号 番号, 出荷明細の実績 一つ, LocalDateTime 今) {
        引当の残り 引当 = 一つ.明細().引当();
        製品在庫 出荷後 = 在庫の保管庫.押さえて読む(引当.鍵(), 今.toLocalDate()).出荷する(一つ.数());
        在庫の保管庫.出庫を記録する(new 製品出庫(
                new 引当の残り(引当.引当(), 出荷後.鍵(), 一つ.数()), 番号.値(), 一つ.明細().行番号(), 今));
    }
}
