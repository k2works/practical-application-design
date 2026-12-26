package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 実際に出荷した日、納品した日、受注明細ごとの数。数の指定がなければ、指示した数をすべて納品する。 */
@ValueObject
public record 納品実績(LocalDate 出荷日, LocalDate 納品日, 確定要求ID 要求, 納品数量一覧 数量) {

    public 納品実績(LocalDate 出荷日, LocalDate 納品日, 確定要求ID 要求) {
        this(出荷日, 納品日, 要求, new 納品数量一覧(List.of()));
    }

    public int 合計() {
        return 数量.合計();
    }
}
