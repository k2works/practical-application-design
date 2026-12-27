package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷後キャンセルの並び（受けた順）。 */
@ValueObject
public record 出荷後キャンセルの一覧(List<出荷後キャンセル> 並び) {

    public 出荷後キャンセルの一覧 {
        並び = List.copyOf(並び);
    }
}
