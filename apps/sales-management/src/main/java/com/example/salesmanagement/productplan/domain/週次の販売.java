package com.example.salesmanagement.productplan.domain;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 商品の、販売開始の週から、いまの週までの、週ごとの販売。 */
@ValueObject
public record 週次の販売(List<週ごとの販売> 週) implements Iterable<週ごとの販売> {

    public 週次の販売 {
        週 = List.copyOf(週);
    }

    public boolean 空() {
        return 週.isEmpty();
    }

    public Stream<週ごとの販売> stream() {
        return 週.stream();
    }

    public long 合計金額() {
        return 週.stream().mapToLong(週ごとの販売::金額).sum();
    }

    @Override
    public Iterator<週ごとの販売> iterator() {
        return 週.iterator();
    }
}
