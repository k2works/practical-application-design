package com.example.productionmanagement.demand.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 週次発注の累計が、月の販売予測を超えた製品。 */
@ValueObject
public record 発注超過(String 顧客名, String 製品名, LocalDate 月, int 予測数, int 発注累計) {
}
