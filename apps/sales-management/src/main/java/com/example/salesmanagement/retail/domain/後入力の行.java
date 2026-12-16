package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/** 紙の控えの 1 行。商品と、個数または重量（g）と、紙に書かれた税込の金額。 */
@ValueObject
public record 後入力の行(商品コード 商品コード, int 個数, 金額 紙の税込金額) {

    private static final long 紙の金額の下限 = 1;

    public 後入力の行 {
        new 下書きの行(商品コード, 個数);
        if (紙の税込金額.円() < 紙の金額の下限) {
            throw new com.example.salesmanagement.shared.業務ルール違反("紙の金額は 1 円以上で入力してください");
        }
    }
}
