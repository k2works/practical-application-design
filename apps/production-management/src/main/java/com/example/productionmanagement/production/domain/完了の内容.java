package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.確定要求ID;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程の完了として、現場で入力した内容。段取時間は、段取のない工程では null。 */
@ValueObject
public record 完了の内容(加工数 加工数, 段取時間 段取時間, 担当者コード 担当者, 確定要求ID 要求) {
}
