package com.example.productionmanagement.quality.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 不良を合わせる切り口。 */
@ValueObject
public record 不良の分類(String 製品名, String 工程名, String 区分) {
}
