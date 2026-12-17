package com.example.salesmanagement.sales.domain;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の顧客別の購入実績の上位。購入金額の大きい順、同額なら購入回数の多い順、さらに同じなら顧客番号の順（Q33）。
 * 購入金額が 0 以下の顧客（取り消して 0 円以下になった顧客）は含まない。
 */
@ValueObject
public record 顧客別の購入実績の一覧(List<顧客別の購入実績> 実績) implements Iterable<顧客別の購入実績> {

    /** 上位として出す顧客の数（Q33）。 */
    public static final int 上位の件数 = 10;

    public 顧客別の購入実績の一覧 {
        実績 = List.copyOf(実績);
    }

    public Stream<顧客別の購入実績> stream() {
        return 実績.stream();
    }

    /** 上位に入った顧客の人数。 */
    public int 人数() {
        return 実績.size();
    }

    public boolean 空である() {
        return 実績.isEmpty();
    }

    @Override
    public Iterator<顧客別の購入実績> iterator() {
        return 実績.iterator();
    }
}
