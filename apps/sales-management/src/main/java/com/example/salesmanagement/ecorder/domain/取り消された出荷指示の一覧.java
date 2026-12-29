package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷指示のあとに取り消された注文の並び（新しい順）。 */
@ValueObject
public record 取り消された出荷指示の一覧(List<取り消された出荷指示> 並び) {

    public 取り消された出荷指示の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<取り消された出荷指示> stream() {
        return 並び.stream();
    }

    public boolean isEmpty() {
        return 並び.isEmpty();
    }
}
