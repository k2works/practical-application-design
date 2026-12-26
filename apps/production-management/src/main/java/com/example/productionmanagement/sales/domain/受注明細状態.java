package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細の状態。次の状態は、その状態へ進める Bolt で足す。 */
@ValueObject
public enum 受注明細状態 {
    受注済,
    計画済,
    引当済,
    出荷指示済,
    納品済,
    取消
}
