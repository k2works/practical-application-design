package com.example.salesmanagement.ecorder.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 配送方法。厳しさは、宣言の順（常温便、冷蔵便、冷凍便）。温度帯の混ざる注文は、いちばん厳しい便にする。 */
@ValueObject
public enum 配送方法 {
    常温便, 冷蔵便, 冷凍便;

    /** 2 つのうち、より厳しい方。 */
    public 配送方法 厳しい方(配送方法 他) {
        return compareTo(他) >= 0 ? this : 他;
    }
}
