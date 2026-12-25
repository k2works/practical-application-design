package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.製品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が決める、月次依頼の内容。 */
@ValueObject
public record 受注の内容(製品コード 製品コード, 受注数量 数量, 納品指定日 納品指定日) {
}
