package com.example.productionmanagement.inventory.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.Repository;

/** 導入時の在庫を受け入れる。 */
@Repository
public interface 移行在庫リポジトリ {

    /** ほかの移行を待たせてから、在庫の記録がある製品を読む。 */
    製品の集まり 押さえて在庫のある製品を読む();

    /** 移行用のロットを作り、検査済の在庫として受払に記録する。 */
    void 受け入れる(移行在庫 一件, LocalDateTime 日時);
}
