package com.example.salesmanagement.shared;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫の引当の窓口が返す引当番号の集まり（ギフトセットは構成商品ごとに複数）。番号は文字列で受け渡す。 */
@ValueObject
public record 引当番号の一覧(List<String> 番号) {

    public 引当番号の一覧 {
        番号 = List.copyOf(番号);
    }

    public Stream<String> 番号の並び() {
        return 番号.stream();
    }
}
