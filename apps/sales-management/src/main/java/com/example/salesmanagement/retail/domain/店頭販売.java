package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 店頭販売（集約ルート・コト）。確定した後は変えない。
 */
@AggregateRoot
public record 店頭販売(@Identity 店頭販売番号 番号, 販売の記録 記録, 販売明細の集まり 明細, 会計の付帯 付帯) {

    public 店頭販売 {
        if (明細.無い()) {
            throw new 業務ルール違反("商品を加えてください");
        }
        付帯 = 付帯 == null ? 会計の付帯.なし : 付帯;
    }

    /** 匿名で、支払手段も選ばない販売。 */
    public 店頭販売(店頭販売番号 番号, 販売の記録 記録, 販売明細の集まり 明細) {
        this(番号, 記録, 明細, 会計の付帯.なし);
    }
}
