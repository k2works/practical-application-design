package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 売上の見出し。元の販売番号は、売上の元になった店頭販売の番号。赤伝が打ち消す元の売上の番号とは別の値。
 */
@ValueObject
public record 売上の伝票(販路 販路, LocalDate 計上日, String 元の販売番号, String 担当者コード) {
}
