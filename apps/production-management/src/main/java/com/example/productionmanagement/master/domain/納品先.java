package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客の納品先。番号は、顧客ごとに 1 から数える。 */
@ValueObject
public record 納品先(int 番号, 納品先の内容 内容) {

    public static final 納品先 未定 = new 納品先(0, new 納品先の内容("未定", null));

    public String 名称() {
        return 内容.名称();
    }

    public boolean 決まっている() {
        return !equals(未定);
    }
}
