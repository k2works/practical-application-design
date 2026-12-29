package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納期を過ぎても、納品が済んでいない受注明細。 */
@ValueObject
public record 未納品の明細(String 受注番号, int 受注行番号, String 顧客名, String 製品名, LocalDate 納期) {
}
