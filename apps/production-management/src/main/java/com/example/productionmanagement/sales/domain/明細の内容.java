package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が決める、1 行分の内容。 */
@ValueObject
public record 明細の内容(製品コード 製品コード, 受注数量 数量, 納品指定日 納品指定日) {

    boolean 同じ製品と納期(明細の内容 ほかの行) {
        return 製品コード.equals(ほかの行.製品コード) && 納品指定日.equals(ほかの行.納品指定日);
    }
}
