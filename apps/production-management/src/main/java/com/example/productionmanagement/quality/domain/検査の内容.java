package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.production.domain.確定要求ID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検査の結果として入力した内容。 */
@ValueObject
public record 検査の内容(検査数 数, 担当者コード 検査者, 確定要求ID 要求) {
}
