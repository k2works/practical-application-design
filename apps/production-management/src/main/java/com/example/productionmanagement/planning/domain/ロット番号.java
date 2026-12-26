package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** ロット番号。作成した日ごとに採番する。 */
@ValueObject
public record ロット番号(String 値) {
}
