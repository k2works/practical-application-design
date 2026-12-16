package com.example.salesmanagement.retail.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売ごとの明細の 1 行（CSV の元）。取消の行は、取り消した日時で、数量と金額を負にして出す。
 * 控え番号は、紙の控えから後入力した販売だけが持つ（なければ null）。顧客の氏名・電話番号・顧客番号は持たない。
 */
@ValueObject
public record 販売ごとの明細の行(
        String 販売番号,
        String 控え番号,
        LocalDateTime 日時,
        boolean 取消,
        boolean 後入力,
        int 行番号,
        String 商品コード,
        String 商品名,
        BigDecimal 数量,
        String 単位,
        long 金額) {
}
