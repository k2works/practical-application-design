package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** まだ納品していない受注明細。納期の早い順に並ぶ。引き当てた数は、不足数を求めるときに差し引く。 */
@ValueObject
public record 受注残(List<受注明細> 値) {

    public 受注残 {
        値 = List.copyOf(値);
    }

    public 受注残 製品の明細(製品コード 製品) {
        return new 受注残(値.stream().filter(明細 -> 明細.製品コード().equals(製品)).toList());
    }

    /** まだロットを作っていない明細。 */
    public 受注残 計画していない明細() {
        return new 受注残(値.stream().filter(受注明細::計画していない).toList());
    }
}
