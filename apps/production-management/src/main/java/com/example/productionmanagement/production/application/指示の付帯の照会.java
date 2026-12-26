package com.example.productionmanagement.production.application;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.標準工程リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.金型一覧;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.版一覧;
import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 生産指示に添える、使用金型と計画の版の照会。 */
@Service
public class 指示の付帯の照会 {

    private final 生産計画リポジトリ 計画の保管庫;
    private final 標準工程リポジトリ 標準工程の保管庫;

    public 指示の付帯の照会(生産計画リポジトリ 計画の保管庫, 標準工程リポジトリ 標準工程の保管庫) {
        this.計画の保管庫 = 計画の保管庫;
        this.標準工程の保管庫 = 標準工程の保管庫;
    }

    /** 当日の週の計画の版。後から載った工程を見つける。 */
    @Transactional(readOnly = true)
    public 版一覧 版(LocalDate 日) {
        return 計画の保管庫.すべての版(new 対象週(日));
    }

    /** いまの標準工程に決めてある使用金型の名称。決めていなければ空。 */
    @Transactional(readOnly = true)
    public String 使用金型(製品コード 製品, 工程コード 工程) {
        金型一覧 金型 = 標準工程の保管庫.すべての金型();
        return 標準工程の保管庫.読む(製品).探す(工程)
                .map(基準 -> 金型.名称(基準.段取().使用金型()))
                .orElse("");
    }
}
