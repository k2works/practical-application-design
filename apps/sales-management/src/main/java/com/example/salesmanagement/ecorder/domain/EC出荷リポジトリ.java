package com.example.salesmanagement.ecorder.domain;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** EC 注文の出荷の記録の保管庫。追記だけで、1 注文に 1 行。 */
@Repository
public interface EC出荷リポジトリ {

    void 記録する(EC出荷 出荷);

    Optional<EC出荷> 探す(EC注文番号 注文);
}
