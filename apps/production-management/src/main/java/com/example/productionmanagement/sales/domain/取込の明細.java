package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検証を通った 1 行。 */
@ValueObject
public record 取込の明細(int 行番号, 顧客側製品コード コード, 製品コード 製品, String 品名, 受注数量 数量, LocalDate 発注日) {
}
