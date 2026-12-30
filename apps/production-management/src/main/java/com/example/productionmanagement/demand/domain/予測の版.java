package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.確定要求ID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込む販売予測の 1 版。 */
@ValueObject
public record 予測の版(顧客コード 顧客, String ファイル名, 予測の明細一覧 明細, 確定要求ID 要求) {
}
