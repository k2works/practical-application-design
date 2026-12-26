package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品を登録する。 */
@Service
public class 製品の登録 {

    private final 製品リポジトリ 保管庫;

    public 製品の登録(製品リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional
    public 製品 登録する(製品の内容 内容) {
        製品 登録する製品 = 製品.新しく作る(保管庫.製品コードを採番する(), 内容);
        保管庫.登録する(登録する製品);
        return 登録する製品;
    }
}
