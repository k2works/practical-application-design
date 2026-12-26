package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.planning.domain.不足分一覧;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注残;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受注残と不足数の照会。 */
@Service
public class 受注残の照会 {

    private final 受注リポジトリ 受注の保管庫;
    private final 製品在庫リポジトリ 在庫の保管庫;
    private final 生産ロットリポジトリ ロットの保管庫;

    public 受注残の照会(受注リポジトリ 受注の保管庫, 製品在庫リポジトリ 在庫の保管庫, 生産ロットリポジトリ ロットの保管庫) {
        this.受注の保管庫 = 受注の保管庫;
        this.在庫の保管庫 = 在庫の保管庫;
        this.ロットの保管庫 = ロットの保管庫;
    }

    @Transactional(readOnly = true)
    public 受注残 受注残() {
        return 受注の保管庫.受注残();
    }

    @Transactional(readOnly = true)
    public 不足分一覧 不足分(受注残 残り) {
        return 不足分一覧.求める(残り, 在庫の保管庫.受注明細ごとの引当数(), 在庫の保管庫.製品別の在庫(),
                ロットの保管庫.未完成ロットの対応数量());
    }
}
