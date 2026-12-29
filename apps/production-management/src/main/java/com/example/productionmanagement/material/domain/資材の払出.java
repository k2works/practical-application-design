package com.example.productionmanagement.material.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.Repository;

/** 工程の完了に使った資材を、在庫から払い出す。 */
@Repository
public interface 資材の払出 {

    /** 完了の加工数と資材構成から、払い出す。手直しの完了は、払い出さない。 */
    void 払い出す(String 実績番号, LocalDateTime 日時);

    /** 訂正した元の実績の払出を戻す。 */
    void 戻す(String 元の実績番号, LocalDateTime 日時);
}
