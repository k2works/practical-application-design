package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 不合格があり、まだ不良を記録しきっていない検査。 */
@ValueObject
public record 不良の残り(String 検査番号, String 製品名, int 不合格数, int 記録済) {

    public int 残り() {
        return 不合格数 - 記録済;
    }

    public void 確かめる(int 数量) {
        if (数量 > 残り()) {
            throw new 業務ルール違反("数量は、まだ記録していない " + 残り() + " 個までにしてください");
        }
    }
}
