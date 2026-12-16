package com.example.salesmanagement.sales.domain;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 期間の売上の実績。 */
@ValueObject
public record 売上の実績の一覧(List<売上の実績> 実績) implements Iterable<売上の実績> {

    public 売上の実績の一覧 {
        実績 = List.copyOf(実績);
    }

    public Stream<売上の実績> stream() {
        return 実績.stream();
    }

    @Override
    public Iterator<売上の実績> iterator() {
        return 実績.iterator();
    }
}
