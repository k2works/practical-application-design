package com.example.salesmanagement.ecorder.application;

import java.util.List;
import java.util.stream.Stream;

/** 一括引当の結果（入力の順）。 */
public record 一括引当の結果(List<引当の行結果> 並び) {

    public 一括引当の結果 {
        並び = List.copyOf(並び);
    }

    public Stream<引当の行結果> 結果() {
        return 並び.stream();
    }
}
