package com.example.productionmanagement.inventory.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 製品在庫リポジトリ。在庫の数は、増減の記録の合計から求める。 */
@Repository
public interface 製品在庫リポジトリ {

    /** 処理が終わるまで、他の人の増減を待たせて読む。まだない在庫は、0 個で作る。 */
    製品在庫 押さえて読む(在庫の鍵 鍵, LocalDate 開始日);

    /** 押さえて読んだ在庫に、入庫を記録する。 */
    void 入庫を記録する(検査入庫 入庫);

    /** 押さえて読んだ在庫に、引当を記録する。 */
    void 引当を記録する(検査時引当 引当);

    /** 受注明細に引き当てて、まだ出荷していない数。受注明細を押さえてから読む。 */
    int 引当数(引当先 先);

    /** 受注明細に引き当てた在庫ごとの、まだ出荷していない数。受注明細を押さえてから読む。 */
    引当の残り一覧 引当の内訳(引当先 先);

    引当数一覧 受注明細ごとの引当数();

    製品別在庫一覧 製品別の在庫();
}
