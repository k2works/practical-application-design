package com.example.salesmanagement.retail.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取消の一覧に出す販売の 1 行。顧客は番号だけで、氏名は持たない。後入力は、紙の控えから入れた販売の印（US-47）。 */
@ValueObject
public record 販売の概要(
        String 番号, LocalDateTime 販売日時, String 顧客番号, long 合計, boolean 取消済み, String 先頭の商品名, int 点数, boolean 後入力) {

    /** どの販売かを見分ける内容。先頭の商品名と、ほかの点数。 */
    public String 内容() {
        return 点数 > 1 ? 先頭の商品名 + " ほか " + (点数 - 1) + " 点" : 先頭の商品名;
    }

    public Optional<String> 顧客() {
        return Optional.ofNullable(顧客番号);
    }
}
