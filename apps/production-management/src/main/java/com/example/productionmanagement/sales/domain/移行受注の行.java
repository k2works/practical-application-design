package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 導入の時点で納品が済んでいない受注の 1 行。受注日と納期は、元の日付のままにする。 */
@ValueObject
public record 移行受注の行(int 行番号, 移行受注の宛先 宛先, 製品コード 製品, 受注数量 数量, LocalDate 納期) {

    public 明細の内容 明細() {
        return new 明細の内容(製品, 数量, new 納品指定日(納期));
    }
}
