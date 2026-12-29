package com.example.productionmanagement.material.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 何を、どれだけ、いつまでに、どこへ頼むか。 */
@ValueObject
public record 発注の内容(資材コード 資材, 発注数量 数量, 発注の期日 期日, String 仕入先名) {
}
