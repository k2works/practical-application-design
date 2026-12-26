package com.example.productionmanagement.shipping.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷を指示したときに付く番号と、指示した日。 */
@ValueObject
public record 出荷の証(出荷番号 番号, LocalDate 指示日) {
}
