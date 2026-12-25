package com.example.salesmanagement.productplan.domain;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 商品の、販路ごとの販売。 */
@ValueObject
public record 販路別の販売(List<販路ごとの販売> 販路) implements Iterable<販路ごとの販売> {

    public 販路別の販売 {
        販路 = List.copyOf(販路);
    }

    public boolean 空() {
        return 販路.isEmpty();
    }

    public Stream<販路ごとの販売> stream() {
        return 販路.stream();
    }

    public BigDecimal 合計数量() {
        return 販路.stream().map(販路ごとの販売::数量).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long 合計金額() {
        return 販路.stream().mapToLong(販路ごとの販売::金額).sum();
    }

    @Override
    public Iterator<販路ごとの販売> iterator() {
        return 販路.iterator();
    }
}
