package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録しようとする行と、顧客・製品・納期が同じ受注明細。重複の可能性がある。 */
@ValueObject
public record 似た受注明細(List<受注明細> 値) {

    public 似た受注明細 {
        値 = List.copyOf(値);
    }

    /** 利用者がまだ確かめていない受注明細が残っているか。 */
    public boolean 確かめていないものがある(確かめた重複 確かめた) {
        return !値.stream().map(明細 -> 明細.番号().表記()).allMatch(確かめた.値()::contains);
    }
}
