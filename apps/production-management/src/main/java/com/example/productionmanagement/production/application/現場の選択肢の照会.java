package com.example.productionmanagement.production.application;

import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.担当者リポジトリ;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 現場の画面に出す、製品、工程、設備、担当者の照会。 */
@Service
public class 現場の選択肢の照会 {

    private final 製品リポジトリ 製品の保管庫;
    private final 工程リポジトリ 工程の保管庫;
    private final 設備リポジトリ 設備の保管庫;
    private final 担当者リポジトリ 担当者の保管庫;

    public 現場の選択肢の照会(製品リポジトリ 製品の保管庫, 工程リポジトリ 工程の保管庫, 設備リポジトリ 設備の保管庫,
            担当者リポジトリ 担当者の保管庫) {
        this.製品の保管庫 = 製品の保管庫;
        this.工程の保管庫 = 工程の保管庫;
        this.設備の保管庫 = 設備の保管庫;
        this.担当者の保管庫 = 担当者の保管庫;
    }

    @Transactional(readOnly = true)
    public 現場の選択肢 選択肢(LocalDate 今日) {
        return new 現場の選択肢(製品の保管庫.すべての製品(), 工程の保管庫.すべての工程(), 設備の保管庫.すべての設備(),
                担当者の保管庫.有効な担当者(今日));
    }
}
