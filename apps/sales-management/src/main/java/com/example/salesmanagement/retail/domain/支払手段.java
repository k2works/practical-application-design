package com.example.salesmanagement.retail.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 会計の支払手段。選ばなくても確定できる。 */
@ValueObject
public enum 支払手段 {
    現金,
    キャッシュレス
}
