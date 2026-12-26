package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.domain.不足分一覧;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.製品ごとの数量;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注残;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受注残と不足数の照会。 */
@Service
public class 受注残の照会 {

    private final 受注リポジトリ 受注の保管庫;
    private final 生産ロットリポジトリ ロットの保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final 工程リポジトリ 工程の保管庫;

    public 受注残の照会(受注リポジトリ 受注の保管庫, 生産ロットリポジトリ ロットの保管庫, 製品リポジトリ 製品の保管庫,
            工程リポジトリ 工程の保管庫) {
        this.受注の保管庫 = 受注の保管庫;
        this.ロットの保管庫 = ロットの保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.工程の保管庫 = 工程の保管庫;
    }

    @Transactional(readOnly = true)
    public 受注残 受注残() {
        return 受注の保管庫.受注残();
    }

    /** 未引当在庫は、在庫の表を作る Bolt 1-5 で差し引く。 */
    @Transactional(readOnly = true)
    public 不足分一覧 不足分(受注残 残り) {
        return 不足分一覧.求める(残り, 製品ごとの数量.なし, ロットの保管庫.未完成ロットの対応数量());
    }

    @Transactional(readOnly = true)
    public 製品一覧 製品() {
        return 製品の保管庫.すべての製品();
    }

    @Transactional(readOnly = true)
    public 工程一覧 工程() {
        return 工程の保管庫.すべての工程();
    }
}
