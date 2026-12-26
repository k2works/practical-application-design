package com.example.productionmanagement.quality.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検査に付ける番号と、検査した日。 */
@ValueObject
public record 検査の証(検査番号 番号, LocalDate 検査日) {
}
