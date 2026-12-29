package com.example.productionmanagement.production.application;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.production.domain.工程の着手;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.production.domain.工程実績一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 誤って記録した着手を取り消す。完了を登録した工程は、取り消せない。 */
@Service
public class 着手の取消 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 工程実績リポジトリ 実績の保管庫;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 着手の取消(生産ロットリポジトリ ロットの保管庫, 工程実績リポジトリ 実績の保管庫, 監査の記録 監査, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.実績の保管庫 = 実績の保管庫;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    @Transactional
    public void 取り消す(ロット番号 番号, int 工順, 担当者コード 担当者, 確定要求ID 要求) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        生産ロット ロット = ロットの保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        工程実績一覧 記録 = 実績の保管庫.完了の実績(List.of(番号));
        記録.着手を取り消せることを確かめる(番号, 工順);
        工程の着手 取消 = new 工程の着手(実績の保管庫.実績番号を採番する(今.toLocalDate()), 番号, 工順, 今, 担当者, 要求);
        実績の保管庫.着手の取消を登録する(取消);
        ロットの保管庫.状態を保存する(ロット.着手を取り消す(記録.着手を除いても記録がある(番号, 工順)));
        監査.取り消した(new 監査の対象("工程実績データ", 取消.番号().値()), "%s 工順 %d の着手の取消".formatted(番号.値(), 工順));
    }
}
