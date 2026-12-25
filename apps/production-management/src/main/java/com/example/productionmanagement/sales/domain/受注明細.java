package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** 受注明細。納期は、登録したときに決めた値を持ち続ける。 */
@Entity
public record 受注明細(
        @Identity 受注明細番号 番号, 製品コード 製品コード, 受注数量 数量, LocalDate 納期, int 納品先番号, 受注明細状態 状態) {
}
