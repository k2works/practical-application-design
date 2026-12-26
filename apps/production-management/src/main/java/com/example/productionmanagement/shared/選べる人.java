package com.example.productionmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 担当者の欄で選べる人。画面が読むので、項目名は英字にする。 */
@ValueObject
public record 選べる人(String code, String name, String department) {
}
