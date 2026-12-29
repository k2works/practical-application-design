package com.example.salesmanagement.ecorder.domain;

import org.jmolecules.ddd.annotation.Repository;

/** 出荷後キャンセルの保管庫。追記だけで、1 注文に 1 行（再送は何もしない）。 */
@Repository
public interface 出荷後キャンセルリポジトリ {

    void 記録する(出荷後キャンセル 記録);

    /** 対応が済んでいないものを、受けた順に。 */
    出荷後キャンセルの一覧 すべて();

    /** 出荷後キャンセルが来ている注文か（対応済みかどうかは問わない）。 */
    boolean 記録がある(EC注文番号 注文);

    /** 対応済みを足す。足したら true。すでに対応済みなら何もせず false（追記だけ）。 */
    boolean 対応済みにする(EC注文番号 注文, java.time.LocalDateTime 対応日時);
}
