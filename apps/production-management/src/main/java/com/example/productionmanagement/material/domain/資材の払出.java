package com.example.productionmanagement.material.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.Repository;

/** 工程の完了に使った資材を、在庫から払い出す。 */
@Repository
public interface 資材の払出 {

    /** 完了の加工数と資材構成から、払い出す。手直しの完了は、払い出さない。 */
    void 払い出す(String 実績番号, LocalDateTime 日時);

    /**
     * 訂正した元の払出を、直した加工数の分に置き換える。元の払出の量を加工数の比で直すので、資材構成を変えた後でも差の分だけが動く。
     * 元が 0 個なら、直した数の分を払い出す。元の加工数があるのに払出がない（構成の登録前の完了など）ときは、何も動かさない。
     */
    void 払い直す(String 元の実績番号, String 実績番号, LocalDateTime 日時);
}
