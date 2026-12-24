package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 週末（日曜）の 24 時時点の残数の合計。
 */
@ValueObject
public record 週末の残数(LocalDate 週末, int 残数) {
}
