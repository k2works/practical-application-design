package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 売上の見出し。元の販売IDは、売上の元になった店頭販売の識別子。赤伝が打ち消す元の売上の番号とは別の値。
 */
@ValueObject
public record 売上の伝票(販路 販路, LocalDate 計上日, long 元の販売ID, String 担当者コード) {
}
