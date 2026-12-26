package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.確定要求ID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 生産管理課が画面から送る、処置の依頼。理由は空でもよい。 */
@ValueObject
public record 処置の依頼(String 理由, 確定要求ID 要求) {
}
