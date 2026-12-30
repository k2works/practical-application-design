package com.example.productionmanagement.export.domain;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 見出しの行を含む表。 */
@ValueObject
public record CSVの表(List<CSVの行> 行) {

    public CSVの表 {
        行 = List.copyOf(行);
    }

    public CSVの表 見出しを付ける(CSVの行 見出し) {
        return new CSVの表(Stream.concat(Stream.of(見出し), 行.stream()).toList());
    }

    public String 文字列() {
        return 行.stream().map(CSVの行::文字列).collect(Collectors.joining());
    }
}
