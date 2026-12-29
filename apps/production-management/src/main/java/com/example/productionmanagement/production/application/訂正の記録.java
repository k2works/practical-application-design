package com.example.productionmanagement.production.application;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.domain.実績の履歴一覧;
import com.example.productionmanagement.production.domain.実績番号;
import com.example.productionmanagement.production.domain.工程実績;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.production.domain.工程実績一覧;
import com.example.productionmanagement.production.domain.訂正の元;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 訂正の行を残して、監査ログに訂正を記録する。 */
@Service
public class 訂正の記録 {

    private final 工程実績リポジトリ 実績の保管庫;
    private final 監査の記録 監査;

    public 訂正の記録(工程実績リポジトリ 実績の保管庫, 監査の記録 監査) {
        this.実績の保管庫 = 実績の保管庫;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 工程実績一覧 現行の実績(ロット番号 番号) {
        return 実績の保管庫.完了の実績(List.of(番号));
    }

    /** 訂正した前の行も含めた記録。入力した日を知るのに使う。 */
    @Transactional(readOnly = true)
    public 実績の履歴一覧 履歴(ロット番号 番号, int 工順) {
        return 実績の保管庫.履歴(番号, 工順);
    }

    @Transactional(readOnly = true)
    public Optional<工程実績> 要求の実績(確定要求ID 要求) {
        return 実績の保管庫.要求の実績(要求);
    }

    @Transactional
    public 実績番号 番号を採番する(LocalDateTime 今) {
        return 実績の保管庫.実績番号を採番する(今.toLocalDate());
    }

    @Transactional
    public 工程実績 残す(工程実績 実績, 訂正の元 元, int 訂正前の数, LocalDateTime 今) {
        実績の保管庫.訂正を登録する(実績, 元, 今);
        監査.訂正した(new 監査の対象("工程実績データ", 実績.番号().値()),
                "%s 工順 %d を %d 個から %d 個に訂正".formatted(
                        実績.ロット().値(), 実績.工順(), 訂正前の数, 実績.内容().加工数().値()));
        return 実績;
    }
}
