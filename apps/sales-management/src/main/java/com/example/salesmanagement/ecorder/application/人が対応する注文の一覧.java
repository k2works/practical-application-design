package com.example.salesmanagement.ecorder.application;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 人が対応する注文の並び（受けた順）。 */
@ValueObject
public record 人が対応する注文の一覧(List<人が対応する注文> 並び) {

    public 人が対応する注文の一覧 {
        並び = List.copyOf(並び);
    }

    public boolean 空か() {
        return 並び.isEmpty();
    }
}
