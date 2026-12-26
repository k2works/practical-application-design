package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.datasource.登録する工程;
import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程の内容;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.shared.登録済み;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 工程を登録し、内容を変える（US-04）。 */
@Service
public class 工程の登録 {

    private final 工程リポジトリ 保管庫;

    public 工程の登録(工程リポジトリ 保管庫) {
        this.保管庫 = 保管庫;
    }

    @Transactional
    public 工程 登録する(工程の内容 内容) {
        保管庫.工程を行う場所().選ぶ(内容.場所());
        工程 登録する工程 = 工程.新しく作る(保管庫.工程コードを採番する(), 内容);
        保管庫.登録する(登録する工程);
        return 登録する工程;
    }

    @Transactional
    public void 変更する(工程コード コード, 工程の内容 内容, int 開いたときの版) {
        保管庫.工程を行う場所().選ぶ(内容.場所());
        if (!保管庫.内容を変える(コード, 内容, 開いたときの版)) {
            throw new 登録済み("ほかの人が先に変えました。いまの内容を確かめて、もう一度入力してください");
        }
    }
}
