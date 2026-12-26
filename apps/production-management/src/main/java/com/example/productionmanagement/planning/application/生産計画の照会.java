package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.出荷期限一覧;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.版一覧;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 週の計画の照会。 */
@Service
public class 生産計画の照会 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 生産計画リポジトリ 計画の保管庫;
    private final Clock 時計;

    public 生産計画の照会(生産ロットリポジトリ ロットの保管庫, 生産計画リポジトリ 計画の保管庫, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.計画の保管庫 = 計画の保管庫;
        this.時計 = 時計;
    }

    public 対象週 今週() {
        return new 対象週(LocalDate.now(時計));
    }

    @Transactional(readOnly = true)
    public ロット一覧 週のロット(対象週 週) {
        return ロットの保管庫.週のロット(週);
    }

    @Transactional(readOnly = true)
    public ロット一覧 予定のないロット() {
        return ロットの保管庫.予定のないロット();
    }

    @Transactional(readOnly = true)
    public 出荷期限一覧 出荷期限() {
        return ロットの保管庫.未完成ロットの出荷期限();
    }

    @Transactional(readOnly = true)
    public 版一覧 版(対象週 週) {
        return 計画の保管庫.すべての版(週);
    }
}
