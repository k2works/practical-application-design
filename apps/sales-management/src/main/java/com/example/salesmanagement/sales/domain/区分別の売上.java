package com.example.salesmanagement.sales.domain;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 区分別の売上。金額の大きい順。 */
@ValueObject
public record 区分別の売上(List<区分の売上> 行) implements Iterable<区分の売上> {

    public 区分別の売上 {
        行 = List.copyOf(行);
    }

    public int 件数() {
        return 行.size();
    }

    public Stream<区分の売上> stream() {
        return 行.stream();
    }

    @Override
    public Iterator<区分の売上> iterator() {
        return 行.iterator();
    }
}
