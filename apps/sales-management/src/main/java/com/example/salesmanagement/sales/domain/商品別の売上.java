package com.example.salesmanagement.sales.domain;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 期間の商品別の売上。 */
@ValueObject
public record 商品別の売上(List<商品の売上> 行) implements Iterable<商品の売上> {

    public 商品別の売上 {
        行 = List.copyOf(行);
    }

    public int 件数() {
        return 行.size();
    }

    public Stream<商品の売上> stream() {
        return 行.stream();
    }

    public long 金額の合計() {
        return 行.stream().mapToLong(商品の売上::金額).sum();
    }

    public 商品別の売上 金額の大きい順() {
        return new 商品別の売上(行.stream().sorted(Comparator.comparingLong(商品の売上::金額).reversed()).toList());
    }

    /**
     * 上位の件数だけを残し、残りは「その他」の 1 行にまとめる。ちょうど上限の件数なら、まとめない。
     * まとめても、金額の合計は変わらない。
     */
    public 商品別の売上 上位に絞る(int 件数) {
        if (行.size() <= 件数) {
            return this;
        }
        long 残り = 行.stream().skip(件数).mapToLong(商品の売上::金額).sum();
        return new 商品別の売上(Stream.concat(行.stream().limit(件数), Stream.of(商品の売上.まとめた分(残り))).toList());
    }

    @Override
    public Iterator<商品の売上> iterator() {
        return 行.iterator();
    }
}
