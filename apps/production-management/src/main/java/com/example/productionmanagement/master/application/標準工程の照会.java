package com.example.productionmanagement.master.application;

import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.標準工程の設定;
import com.example.productionmanagement.master.domain.標準工程の選択肢;
import com.example.productionmanagement.master.domain.標準工程リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 製品の標準工程と、設定で選べる値の照会。 */
@Service
public class 標準工程の照会 {

    private final 標準工程リポジトリ 保管庫;
    private final 工程リポジトリ 工程の保管庫;
    private final 設備リポジトリ 設備の保管庫;

    public 標準工程の照会(標準工程リポジトリ 保管庫, 工程リポジトリ 工程の保管庫, 設備リポジトリ 設備の保管庫) {
        this.保管庫 = 保管庫;
        this.工程の保管庫 = 工程の保管庫;
        this.設備の保管庫 = 設備の保管庫;
    }

    @Transactional(readOnly = true)
    public 標準工程の設定 標準工程(製品コード コード) {
        return 保管庫.読む(コード);
    }

    @Transactional(readOnly = true)
    public 標準工程の選択肢 選択肢() {
        return new 標準工程の選択肢(
                工程の保管庫.すべての工程(), 設備の保管庫.すべての設備(), 保管庫.すべての金型());
    }
}
