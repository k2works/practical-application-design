package com.example.salesmanagement.sales.domain;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 期間の、日別の売上の実績。 */
@ValueObject
public record 日別の実績の一覧(List<日別の実績> 日別) implements Iterable<日別の実績> {

    public 日別の実績の一覧 {
        日別 = List.copyOf(日別);
    }

    public Stream<日別の実績> stream() {
        return 日別.stream();
    }

    @Override
    public Iterator<日別の実績> iterator() {
        return 日別.iterator();
    }
}
