package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が決める、月次依頼の内容。すべての明細を、同じ納品先に届ける。 */
@ValueObject
public record 受注の内容(int 納品先番号, 明細の内容一覧 明細) {
}
