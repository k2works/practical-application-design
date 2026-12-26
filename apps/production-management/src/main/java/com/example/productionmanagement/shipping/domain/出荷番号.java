package com.example.productionmanagement.shipping.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷番号。出荷を指示した年月ごとに採番する。納品書の番号を兼ねる。 */
@ValueObject
public record 出荷番号(String 値) {
}
