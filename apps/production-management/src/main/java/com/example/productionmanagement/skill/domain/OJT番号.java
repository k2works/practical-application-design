package com.example.productionmanagement.skill.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** OJT の計画を区別する番号。 */
@ValueObject
public record OJT番号(int 値) {
}
