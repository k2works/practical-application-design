package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.stock.domain.ロットの鍵;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 企画に紐づいたロット。残数と期限は、在庫から導いた、いまの値。
 */
@ValueObject
public record 紐づいたロット(ロットの鍵 ロット, LocalDate 期限, int 残数) {
}
