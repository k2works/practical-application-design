package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売に付く、顧客と支払手段。どちらも任意で、顧客がなければ匿名の販売になる。
 * 顧客は番号だけを持ち、氏名や電話番号は持たない。
 */
@ValueObject
public record 会計の付帯(顧客番号 顧客番号, 支払手段 支払手段) {

    public static final 会計の付帯 なし = new 会計の付帯(null, null);

    public Optional<顧客番号> 顧客() {
        return Optional.ofNullable(顧客番号);
    }

    public Optional<支払手段> 支払() {
        return Optional.ofNullable(支払手段);
    }
}
