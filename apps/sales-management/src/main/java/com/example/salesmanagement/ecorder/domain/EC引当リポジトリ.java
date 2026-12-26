package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.引当番号の一覧;
import org.jmolecules.ddd.annotation.Repository;

/** EC 注文が持つ在庫の引当の保管庫。追記だけで、いま持っている引当は、引当番号ごとの最後の行から導く。 */
@Repository
public interface EC引当リポジトリ {

    /** 引当を持った、と記録する。 */
    void 記録する(EC注文番号 番号, 引当番号の一覧 引当);

    /** いま持っている引当（引当のあと、まだ戻していないもの）。 */
    引当番号の一覧 持っている引当(EC注文番号 番号);

    /** 引当を戻した、と記録する。 */
    void 戻した(EC注文番号 番号, 引当番号の一覧 引当);
}
