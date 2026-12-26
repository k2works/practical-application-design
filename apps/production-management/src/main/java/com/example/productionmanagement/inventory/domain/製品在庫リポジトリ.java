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

    製品別在庫一覧 製品別の在庫();
}
