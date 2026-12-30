package com.example.productionmanagement.export.application;

import com.example.productionmanagement.export.domain.CSVの表;
import com.example.productionmanagement.export.domain.出力の依頼;
import com.example.productionmanagement.export.domain.出力の検索;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 原価計算に使うデータを出力し、出力した事実を監査ログに残す（US-54）。 */
@Service
public class 原価データの出力 {

    private final 出力の検索 検索;
    private final 監査の記録 監査;

    public 原価データの出力(出力の検索 検索, 監査の記録 監査) {
        this.検索 = 検索;
        this.監査 = 監査;
    }

    @Transactional
    public CSVの表 出力する(出力の依頼 依頼) {
        CSVの表 表 = 検索.読む(依頼).見出しを付ける(依頼.種類().見出し());
        監査.確定した(new 監査の対象("エクスポート", 依頼.種類().name()),
                "%s %s〜%s".formatted(依頼.種類().名前(), 依頼.期間().開始(), 依頼.期間().終了()));
        return 表;
    }
}
