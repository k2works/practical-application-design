package com.example.accounting.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 勘定科目の一覧。
 * 表示順に並ぶ。
 */
@ValueObject
public record 勘定科目の一覧(List<勘定科目> 値) {

    public 勘定科目の一覧 {
        値 = List.copyOf(値);
    }
}
