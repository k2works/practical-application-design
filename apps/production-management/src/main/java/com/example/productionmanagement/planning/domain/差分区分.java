package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 前の版との違いの種類。設備の変更は、予定日変更に含める。 */
@ValueObject
public enum 差分区分 {
    追加,
    削除,
    予定日変更,
    段取順変更,
    数量変更
}
