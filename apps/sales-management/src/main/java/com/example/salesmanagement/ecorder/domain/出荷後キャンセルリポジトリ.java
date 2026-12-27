package com.example.salesmanagement.ecorder.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 出荷後キャンセルの保管庫。追記だけで、1 注文に 1 行（再送は何もしない）。 */
@Repository
public interface 出荷後キャンセルリポジトリ {

    void 記録する(出荷後キャンセル 記録);

    /** 受けた順。 */
    出荷後キャンセルの一覧 すべて();
}
