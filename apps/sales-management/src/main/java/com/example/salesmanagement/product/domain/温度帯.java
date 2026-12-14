package com.example.salesmanagement.product.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 温度帯。
 */
@ValueObject
public enum 温度帯 {
    冷蔵,
    冷凍,
    常温
}
