package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取込番号。「IM-年月-連番」。 */
@ValueObject
public record 取込番号(String 値) {
}
