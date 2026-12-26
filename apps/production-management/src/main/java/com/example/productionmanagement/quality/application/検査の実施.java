package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.master.domain.担当者リポジトリ;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査の証;
import com.example.productionmanagement.quality.domain.検査リポジトリ;
import com.example.productionmanagement.quality.domain.検査待ち;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査待ちのロットを検査し、結果を記録して、合格した数を製品在庫に載せる。検査の登録と同じ処理の中で行う。 */
@Service
public class 検査の実施 {

    private final 工程実績リポジトリ 実績の保管庫;
    private final 検査リポジトリ 検査の保管庫;
    private final 担当者リポジトリ 担当者の保管庫;
    private final 合格数の計上 計上;

    public 検査の実施(工程実績リポジトリ 実績の保管庫, 検査リポジトリ 検査の保管庫, 担当者リポジトリ 担当者の保管庫,
            合格数の計上 計上) {
        this.実績の保管庫 = 実績の保管庫;
        this.検査の保管庫 = 検査の保管庫;
        this.担当者の保管庫 = 担当者の保管庫;
        this.計上 = 計上;
    }

    @Transactional
    public 検査 検査する(生産ロット ロット, 検査の内容 内容, LocalDateTime 今) {
        LocalDate 今日 = 今.toLocalDate();
        担当者の保管庫.有効な担当者(今日).選ぶ(内容.検査者());
        検査 検査 = 検査待ち.作る(ロット, 実績の保管庫.完了の実績(List.of(ロット.番号())))
                .検査する(内容, new 検査の証(検査の保管庫.検査番号を採番する(今日), 今日));
        検査の保管庫.登録する(検査);
        計上.計上する(検査, 今);
        return 検査;
    }
}
