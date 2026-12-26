package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.master.domain.担当者リポジトリ;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査の画面に出す、製品と担当者の照会。 */
@Service
public class 検査の選択肢の照会 {

    private final 製品リポジトリ 製品の保管庫;
    private final 担当者リポジトリ 担当者の保管庫;
    private final Clock 時計;

    public 検査の選択肢の照会(製品リポジトリ 製品の保管庫, 担当者リポジトリ 担当者の保管庫, Clock 時計) {
        this.製品の保管庫 = 製品の保管庫;
        this.担当者の保管庫 = 担当者の保管庫;
        this.時計 = 時計;
    }

    @Transactional(readOnly = true)
    public 検査の選択肢 選択肢() {
        return new 検査の選択肢(製品の保管庫.すべての製品(), 担当者の保管庫.有効な担当者(LocalDate.now(時計)));
    }
}
