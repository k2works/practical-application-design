package com.example.productionmanagement.production.application;

import com.example.productionmanagement.master.domain.使用金型一覧;
import com.example.productionmanagement.master.domain.標準工程リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.版一覧;
import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import java.time.LocalDate;
import java.util.List;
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

    /** いまの標準工程に決めてある使用金型。製品をまとめて読む。 */
    @Transactional(readOnly = true)
    public 使用金型一覧 使用金型(List<製品コード> 製品) {
        return 標準工程の保管庫.使用金型(製品.stream().distinct().toList());
    }
}
