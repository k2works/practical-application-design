package com.example.salesmanagement.retail.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取消の一覧に出す販売の 1 行。顧客は番号だけで、氏名は持たない。 */
@ValueObject
public record 販売の概要(String 番号, LocalDateTime 販売日時, String 顧客番号, long 合計, boolean 取消済み) {

    public Optional<String> 顧客() {
        return Optional.ofNullable(顧客番号);
    }
}
