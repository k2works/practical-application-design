package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の並び（まとめて読んだ結果）。 */
@ValueObject
public record EC注文の一覧(List<EC注文> 並び) {

    public EC注文の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<EC注文> stream() {
        return 並び.stream();
    }

    public boolean isEmpty() {
        return 並び.isEmpty();
    }
}
