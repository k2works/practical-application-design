package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** まだ納品していない受注明細。納期の早い順に並ぶ。引当と出荷を差し引くのは、それらを作る Bolt で足す。 */
@ValueObject
public record 受注残(List<受注明細> 値) {

    public 受注残 {
        値 = List.copyOf(値);
    }

    /** まだロットを作っていない明細。 */
    public 受注残 計画していない明細() {
        return new 受注残(値.stream().filter(受注明細::計画していない).toList());
    }
}
