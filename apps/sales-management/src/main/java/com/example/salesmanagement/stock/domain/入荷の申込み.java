package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 入荷の申込み。入荷画面で入力した内容。判定の前の値で、期限と理由は空でもよい。
 */
@ValueObject
public record 入荷の申込み(
        String 仕入先コード, 商品コード 商品コード, LocalDate 入荷日,
        int 入荷数量, int 受入数量, 期限 期限, String 理由) {
}
