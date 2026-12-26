package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.納品先の内容;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客の内容;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 顧客を、発注条件と最初の納品先とともに登録する（US-03）。 */
@Service
public class 顧客の登録 {

    private final 顧客リポジトリ 保管庫;

    public 顧客の登録(顧客リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional
    public 顧客 登録する(顧客の内容 内容, 納品先の内容 最初の納品先) {
        顧客 登録した顧客 = 顧客.新しく作る(保管庫.顧客コードを採番する(), 内容, 最初の納品先);
        保管庫.登録する(登録した顧客);
        return 登録した顧客;
    }
}
