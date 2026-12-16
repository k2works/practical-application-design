package com.example.salesmanagement.shared;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客の購買履歴。新しい順。 */
@ValueObject
public record 購買履歴(List<購買の記録> 記録) implements Iterable<購買の記録> {

    public 購買履歴 {
        記録 = List.copyOf(記録);
    }

    /** 取り消していない購買がない顧客（初回）か。取り消した販売は、来店にも購買にも数えない。 */
    public boolean 初回である() {
        return 記録.stream().allMatch(購買の記録::取消);
    }

    @Override
    public Iterator<購買の記録> iterator() {
        return 記録.iterator();
    }
}
