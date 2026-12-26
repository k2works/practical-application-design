package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文を引き当てるときの 1 行。自社の商品と数量（同じ商品の明細は、数量を足してある）。 */
@ValueObject
public record EC引当の行(商品コード 商品, int 数量) {

    private static final int 最小の数量 = 1;

    public EC引当の行 {
        if (数量 < 最小の数量) {
            throw new 業務ルール違反("引当の数量は 1 以上にしてください");
        }
    }
}
