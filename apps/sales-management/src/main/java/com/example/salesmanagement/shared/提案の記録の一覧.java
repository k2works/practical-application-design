package com.example.salesmanagement.shared;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客の提案履歴。新しい順。 */
@ValueObject
public record 提案の記録の一覧(List<提案の記録の表示> 記録) implements Iterable<提案の記録の表示> {

    public 提案の記録の一覧 {
        記録 = List.copyOf(記録);
    }

    public boolean 無い() {
        return 記録.isEmpty();
    }

    @Override
    public Iterator<提案の記録の表示> iterator() {
        return 記録.iterator();
    }
}
