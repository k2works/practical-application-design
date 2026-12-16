package com.example.salesmanagement.retail.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある日の販売の一覧。新しい順。 */
@ValueObject
public record 販売の一覧(List<販売の概要> 行) implements Iterable<販売の概要> {

    public 販売の一覧 {
        行 = List.copyOf(行);
    }

    public boolean 無い() {
        return 行.isEmpty();
    }

    @Override
    public Iterator<販売の概要> iterator() {
        return 行.iterator();
    }
}
