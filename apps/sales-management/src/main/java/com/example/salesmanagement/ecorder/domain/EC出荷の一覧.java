package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 出荷の並び。 */
@ValueObject
public record EC出荷の一覧(List<EC出荷> 並び) {

    public EC出荷の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<EC出荷> stream() {
        return 並び.stream();
    }

    public boolean isEmpty() {
        return 並び.isEmpty();
    }
}
