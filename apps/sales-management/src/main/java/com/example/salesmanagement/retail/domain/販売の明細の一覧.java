package com.example.salesmanagement.retail.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 件の販売の明細。行の順。 */
@ValueObject
public record 販売の明細の一覧(List<販売の明細> 行) implements Iterable<販売の明細> {

    public 販売の明細の一覧 {
        行 = List.copyOf(行);
    }

    public boolean 無い() {
        return 行.isEmpty();
    }

    @Override
    public Iterator<販売の明細> iterator() {
        return 行.iterator();
    }
}
