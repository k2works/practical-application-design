package com.example.productionmanagement.inventory.domain;

import java.util.function.Predicate;
import com.example.productionmanagement.master.domain.製品コード;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫のある製品の一覧。 */
@ValueObject
public record 製品別在庫一覧(List<製品別在庫> 値) {

    public 製品別在庫一覧 {
        値 = List.copyOf(値);
    }

    /** 載っていない製品は 0。 */
    public int 未引当数(製品コード 製品) {
        return 値.stream().filter(在庫 -> 在庫.製品().equals(製品)).mapToInt(製品別在庫::未引当数).sum();
    }

    public 製品別在庫一覧 絞る(Predicate<製品コード> 残す) {
        return new 製品別在庫一覧(値.stream().filter(在庫 -> 残す.test(在庫.製品())).toList());
    }
}
