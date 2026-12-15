package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** マスタの変更の種類。変更履歴データの操作種別と同じ。 */
@ValueObject
public enum 変更の種類 {
    INSERT,
    UPDATE,
    DELETE
}
