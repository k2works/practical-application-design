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

    @Override
    public Iterator<購買の記録> iterator() {
        return 記録.iterator();
    }
}
