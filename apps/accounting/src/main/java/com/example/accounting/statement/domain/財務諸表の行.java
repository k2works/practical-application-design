package com.example.accounting.statement.domain;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 財務諸表の 1 行。見出しの小計の行と、科目の行がある。当期の利益の行には、勘定科目がない。 */
@ValueObject
public record 財務諸表の行(String 名称, 金額 金額, boolean 科目の行, Optional<勘定科目コード> 科目) {

    static 財務諸表の行 小計(String 名称, 金額 金額) {
        return new 財務諸表の行(名称, 金額, false, Optional.empty());
    }
}
