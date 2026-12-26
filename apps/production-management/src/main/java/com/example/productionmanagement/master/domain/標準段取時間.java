package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 金型の交換と材料の準備にかかる、標準の分。 */
@ValueObject
public record 標準段取時間(int 分) {

    private static final int 上限 = 1_440;

    public 標準段取時間 {
        if (分 < 0 || 分 > 上限) {
            throw new 業務ルール違反("標準段取時間は、0〜1,440 分の整数で入力してください");
        }
    }
}
