package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.jmolecules.ddd.annotation.Repository;

/** 製品在庫リポジトリ。在庫の数は、増減の記録の合計から求める。 */
@Repository
public interface 製品在庫リポジトリ {

    /** 処理が終わるまで、他の人の増減を待たせて読む。まだない在庫は、0 個で作る。 */
    製品在庫 押さえて読む(在庫の鍵 鍵, LocalDate 開始日);

    /** 押さえて読んだ在庫に、入庫を記録する。 */
    void 入庫を記録する(検査入庫 入庫);

    /** 押さえて読んだ在庫に、引当を記録する。 */
    void 引当を記録する(在庫引当 引当);

    /** 押さえて読んだ在庫に、引当の取消を記録する。 */
    void 引当の取消を記録する(引当の残り 引当, LocalDateTime 日時);

    /** 処理が終わるまで、他の人の増減を待たせて、割り当てていない在庫を読む。受注明細を押さえてから呼ぶ。 */
    引き当てられる在庫 押さえて探す(製品コード 製品);

    引き当てられる在庫 引き当てられる在庫(製品コード 製品);

    /** この要求の番号の引当を、すでに記録したか。 */
    boolean 引当を記録済み(UUID 要求);

    /** 押さえて読んだ在庫に、出荷による払出を記録する。 */
    void 出庫を記録する(製品出庫 出庫);

    /** 受注明細に引き当てて、まだ出荷していない数。受注明細を押さえてから読む。 */
    int 引当数(引当先 先);

    /** 受注明細に引き当てた在庫ごとの、まだ出荷していない数。受注明細を押さえてから読む。 */
    引当の残り一覧 引当の内訳(引当先 先);

    引当数一覧 受注明細ごとの引当数();

    製品別在庫一覧 製品別の在庫();

    在庫の点検 点検する();
}
