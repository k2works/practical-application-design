package com.example.salesmanagement.shared;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の売上の行の集まり（1 つの EC 注文の全行）。 */
@ValueObject
public record EC売上の行の一覧(List<EC売上の行> 並び) {

    public EC売上の行の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<EC売上の行> 行() {
        return 並び.stream();
    }
}
