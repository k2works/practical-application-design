package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の要約の集まり（保留を先頭に、新しい順）。 */
@ValueObject
public record EC注文の要約の一覧(List<EC注文の要約> 並び) {

    public EC注文の要約の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<EC注文の要約> 要約() {
        return 並び.stream();
    }

    public boolean 空か() {
        return 並び.isEmpty();
    }
}
