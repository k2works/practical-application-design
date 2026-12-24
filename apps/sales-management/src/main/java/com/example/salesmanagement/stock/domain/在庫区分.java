package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 在庫区分。入荷で受け入れるのは原料。仕掛品・製品は製造（IT25 以降）で足す。
 */
@ValueObject
public enum 在庫区分 {
    原料
}
