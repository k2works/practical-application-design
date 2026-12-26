package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文を引き当てる行の集まり（商品ごとに 1 行。最初に出た順）。 */
@ValueObject
public record EC引当の行の一覧(List<EC引当の行> 並び) {

    public EC引当の行の一覧 {
        並び = List.copyOf(並び);
    }

    public Stream<EC引当の行> 行() {
        return 並び.stream();
    }

    public int 件数() {
        return 並び.size();
    }
}
