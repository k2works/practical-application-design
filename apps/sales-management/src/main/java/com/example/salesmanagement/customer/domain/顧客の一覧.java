package com.example.salesmanagement.customer.domain;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客のまとまり。同じ識別の候補を、人に示すために使う。 */
@ValueObject
public record 顧客の一覧(List<顧客> 顧客) implements Iterable<顧客> {

    public 顧客の一覧 {
        顧客 = List.copyOf(顧客);
    }

    public boolean 空である() {
        return 顧客.isEmpty();
    }

    public boolean 会員番号が同じ顧客がいる(会員番号 会員) {
        return 顧客.stream().anyMatch(候補 -> 会員.equals(候補.識別().会員番号()));
    }

    public Stream<String> 顧客番号の一覧() {
        return 顧客.stream().map(候補 -> 候補.顧客番号().値()).filter(Objects::nonNull);
    }

    @Override
    public Iterator<顧客> iterator() {
        return 顧客.iterator();
    }
}
