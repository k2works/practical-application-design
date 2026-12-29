package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 棚卸と在庫調整の保管。 */
@Repository
public interface 棚卸リポジトリ {

    /** いまの在庫を帳簿数にして、棚卸を始める。 */
    棚卸 始める(LocalDate 棚卸日);

    Optional<棚卸> 読む(String 番号);

    棚卸一覧 すべての棚卸();

    /** 版が変わっていたら、断る。 */
    void 保存する(棚卸 棚卸);

    /** 処理が終わるまで、他の人の増減を待たせて読む。 */
    調整する在庫 押さえて読む(製品コード 製品);

    /** 処理が終わるまで他の人の増減を待たせて、製品のいまの在庫数を数える。 */
    int 押さえて数える(製品コード 製品);

    /** 差異を在庫調整に残し、割り付けた数を受払に記録する。 */
    void 調整を記録する(棚卸 棚卸, 棚卸明細 明細, 在庫の調整一覧 調整, LocalDateTime 日時);

    /** 製品の、いま引き当てている数。 */
    int 引当済数(製品コード 製品);

    /** 引き当てた数のうち、出荷を指示して、納品をまだ登録していない数。 */
    int 出荷の指示中の数(製品コード 製品);
}
