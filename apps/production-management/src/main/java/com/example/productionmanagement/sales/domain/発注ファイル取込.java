package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 確定した取込の記録。追記だけで、書き換えない。 */
@ValueObject
public record 発注ファイル取込(取込番号 番号, 顧客コード 顧客, String ファイル名, String ハッシュ, LocalDate 発注日, 取込方式 方式,
        int 総行数, int 取込行数, 確定要求ID 要求) {
}
