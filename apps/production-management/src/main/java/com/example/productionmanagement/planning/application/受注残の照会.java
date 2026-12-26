package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.inventory.domain.引当数一覧;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.不足分一覧;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.突合の明細一覧;
import com.example.productionmanagement.planning.domain.計画中の数一覧;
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

    /** 引き当てて、まだ出荷していない数。 */
    @Transactional(readOnly = true)
    public 引当数一覧 引当数() {
        return 在庫の保管庫.受注明細ごとの引当数();
    }

    /** 完成していないロットで作っている数。 */
    @Transactional(readOnly = true)
    public 計画中の数一覧 計画中の数() {
        return ロットの保管庫.受注明細ごとの計画中の数();
    }

    @Transactional(readOnly = true)
    public int 見込で計画中の数(製品コード 製品) {
        return ロットの保管庫.見込で計画中の数(製品);
    }

    /** 出荷期限を超える予定のロット。 */
    @Transactional(readOnly = true)
    public ロット一覧 納期超過のロット() {
        return ロットの保管庫.未完成のロット().納期超過(ロットの保管庫.未完成ロットの出荷期限());
    }

    /** 1 つの製品の受注明細を、引当の状況と候補を添えて並べる。 */
    @Transactional(readOnly = true)
    public 突合の明細一覧 突合(受注残 残り, 製品コード 製品) {
        return 突合の明細一覧.作る(残り.製品の明細(製品), 在庫の保管庫.受注明細ごとの引当数(),
                ロットの保管庫.受注明細ごとの計画中の数(), 在庫の保管庫.引き当てられる在庫(製品));
    }

    @Transactional(readOnly = true)
    public 不足分一覧 不足分(受注残 残り) {
        return 不足分一覧.求める(残り, 在庫の保管庫.受注明細ごとの引当数(), 在庫の保管庫.製品別の在庫(),
                ロットの保管庫.未完成ロットの対応数量());
    }
}
