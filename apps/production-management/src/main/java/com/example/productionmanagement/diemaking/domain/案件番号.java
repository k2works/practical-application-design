package com.example.productionmanagement.diemaking.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** DC-、受領日の年月、4 桁の連番。 */
@ValueObject
public record 案件番号(String 値) {
}
