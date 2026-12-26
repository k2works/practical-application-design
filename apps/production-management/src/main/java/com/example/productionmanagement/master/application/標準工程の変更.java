package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.標準工程の設定;
import com.example.productionmanagement.master.domain.標準工程リポジトリ;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品の標準工程、使用金型、基準日程を設定する（US-02）。 */
@Service
public class 標準工程の変更 {

    private final 標準工程リポジトリ 保管庫;
    private final 標準工程の照会 照会;

    public 標準工程の変更(標準工程リポジトリ 保管庫, 標準工程の照会 照会) {
        this.保管庫 = 保管庫;
        this.照会 = 照会;
    }

    @Transactional
    public void 設定する(製品 製品, 標準工程の設定 設定, int 開いたときの版) {
        設定.確かめる(製品.内容().区分(), 照会.選択肢());
        if (!保管庫.設定する(製品.コード(), 設定, 開いたときの版)) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめて、もう一度入力してください");
        }
    }
}
