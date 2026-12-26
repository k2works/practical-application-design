package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** いま保留の EC 注文の番号の集まり（取り込んだ順）。 */
@ValueObject
public record 保留の注文の番号(List<EC注文番号> 並び) {

    public 保留の注文の番号 {
        並び = List.copyOf(並び);
    }

    public Stream<EC注文番号> 番号() {
        return 並び.stream();
    }
}
