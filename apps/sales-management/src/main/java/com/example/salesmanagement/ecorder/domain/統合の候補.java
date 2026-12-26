package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import org.jmolecules.ddd.annotation.ValueObject;

/** 統合の候補になる既存の顧客。電話番号の一致か、メールの一致の、少なくとも一方がある。 */
@ValueObject
public record 統合の候補(顧客番号 顧客, boolean 電話の一致, boolean メールの一致) {

    public 統合の候補 {
        if (!電話の一致 && !メールの一致) {
            throw new 業務ルール違反("電話番号もメールも一致しない顧客は、統合の候補にしません");
        }
    }
}
