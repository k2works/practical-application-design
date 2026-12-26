package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 日あたりの加工数。 */
@ValueObject
public record 基準日程(int 加工数) {

    private static final int 上限 = 999_999;

    public 基準日程 {
        if (加工数 < 1 || 加工数 > 上限) {
            throw new 業務ルール違反("1 日の加工数は、1〜999,999 の整数で入力してください");
        }
    }
}
