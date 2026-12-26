package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の一覧ファイル;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品を CSV で一括登録する（UC-25 4a）。 */
@Service
public class 製品の一括登録 {

    private final 製品リポジトリ 保管庫;

    public 製品の一括登録(製品リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    /** 誤りがあれば何も登録せず、行ごとの理由を返す。 */
    @Transactional
    public 製品の一覧ファイル 登録する(byte[] ファイル) {
        製品の一覧ファイル 読んだ結果 = 製品の一覧ファイル.読む(ファイル, 保管庫.すべての製品());
        if (読んだ結果.登録できる()) {
            読んだ結果.内容().値().forEach(内容 -> 保管庫.登録する(製品.新しく作る(保管庫.製品コードを採番する(), 内容)));
        }
        return 読んだ結果;
    }
}
