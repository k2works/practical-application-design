package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 条件に合う受注明細。納期の早い順に並ぶ。 */
@ValueObject
public record 受注状況一覧(List<受注状況> 値) {

    public static final int 表示の上限 = 200;

    public 受注状況一覧 {
        値 = List.copyOf(値);
    }

    /** 上限より 1 件多く読んで、続きがあるかを確かめる。 */
    public static int 読む件数() {
        return 表示の上限 + 1;
    }

    public boolean 続きがある() {
        return 値.size() > 表示の上限;
    }

    public 受注状況一覧 表示する分() {
        return new 受注状況一覧(値.stream().limit(表示の上限).toList());
    }
}
