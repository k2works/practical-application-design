package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** プレス加工で使う金型。 */
@ValueObject
public record 金型(金型コード コード, String 名称) {
}
