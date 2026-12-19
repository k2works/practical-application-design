package com.example.salesmanagement.product.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 温度帯。
 */
@ValueObject
public enum 温度帯 {
    冷蔵(1),
    冷凍(2),
    常温(0);

    private final int 厳しさ;

    温度帯(int 厳しさ) {
        this.厳しさ = 厳しさ;
    }

    /** 2 つのうち、より低い温度で扱う方。冷凍、冷蔵、常温の順に厳しい（US-05）。 */
    public 温度帯 厳しい方(温度帯 他) {
        return 厳しさ >= 他.厳しさ ? this : 他;
    }
}
