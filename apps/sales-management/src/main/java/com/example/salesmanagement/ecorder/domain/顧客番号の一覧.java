package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客番号の集まり（保管庫が、メールの一致した統合済みの顧客を返すのに使う）。 */
@ValueObject
public record 顧客番号の一覧(List<顧客番号> 並び) {

    public 顧客番号の一覧 {
        並び = List.copyOf(並び);
    }
}
