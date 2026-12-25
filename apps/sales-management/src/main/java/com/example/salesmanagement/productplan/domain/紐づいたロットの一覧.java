package com.example.salesmanagement.productplan.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 企画に紐づいたロットの一覧。紐づけた順に並ぶ。
 */
@ValueObject
public record 紐づいたロットの一覧(List<紐づいたロット> ロット) {

    public 紐づいたロットの一覧 {
        ロット = List.copyOf(ロット);
    }

    public int 件数() {
        return ロット.size();
    }
}
