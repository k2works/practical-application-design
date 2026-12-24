package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 引当の計画。候補から割り当てた明細と、足りなかった数量。不足があれば確定しない。
 */
@ValueObject
public record 引当の計画(引当明細の一覧 明細, int 不足数量) {

    public boolean 確定できる() {
        return 不足数量 == 0;
    }
}
