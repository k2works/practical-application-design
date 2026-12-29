package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.確定要求ID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.Repository;

/** 資材在庫リポジトリ。 */
@Repository
public interface 資材在庫リポジトリ {

    /** 在庫の行を押さえて、いまの数を読む。 */
    BigDecimal 押さえて数える(資材コード 資材);

    在庫一覧 在庫();

    void 調整する(資材の数え直し 数え直し, LocalDateTime 日時, 確定要求ID 要求);
}
