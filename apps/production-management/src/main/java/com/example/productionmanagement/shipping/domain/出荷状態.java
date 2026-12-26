package com.example.productionmanagement.shipping.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷の状態。出荷済と取消は、それらを作る Bolt で足す。 */
@ValueObject
public enum 出荷状態 {
    出荷指示,
    納品済,
    取消
}
