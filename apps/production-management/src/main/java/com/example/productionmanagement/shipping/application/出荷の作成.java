package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.shipping.domain.出荷待ち一覧;
import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.shipping.domain.出荷;
import com.example.productionmanagement.shipping.domain.出荷の証;
import com.example.productionmanagement.shipping.domain.出荷リポジトリ;
import com.example.productionmanagement.shipping.domain.出荷待ち;
import com.example.productionmanagement.shipping.domain.指示の内容;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 引当の内訳から出荷を作って残し、指示した事実を監査ログにも残す。 */
@Service
public class 出荷の作成 {

    private final 出荷リポジトリ 出荷の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;
    private final 監査の記録 監査;

    public 出荷の作成(出荷リポジトリ 出荷の保管庫, 製品在庫リポジトリ 在庫の保管庫, 監査の記録 監査) {
        this.出荷の保管庫 = 出荷の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
        this.監査 = 監査;
    }

    @Transactional
    public 出荷 作る(出荷待ち一覧 待ち, 指示の内容 内容, LocalDate 今日) {
        出荷 出荷 = 待ち.指示する(内容, 引当を集める(待ち), new 出荷の証(出荷の保管庫.出荷番号を採番する(今日), 今日));
        出荷の保管庫.登録する(出荷);
        監査.確定した(new 監査の対象("出荷データ", 出荷.番号().値()),
                "%s %d 個".formatted(出荷.受注明細().表記(), 出荷.明細().合計()));
        return 出荷;
    }

    private 引当の残り一覧 引当を集める(出荷待ち一覧 待ち) {
        return new 引当の残り一覧(待ち.値().stream()
                .map(出荷待ち::受注明細)
                .flatMap(番号 -> 在庫の保管庫.引当の内訳(new 引当先(番号.受注番号().値(), 番号.行番号())).値().stream())
                .toList());
    }
}
