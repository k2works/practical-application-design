package com.example.salesmanagement.retail.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある日の販売の一覧。新しい順。 */
@ValueObject
public record 販売の一覧(List<販売の概要> 行) implements Iterable<販売の概要> {

    /** 画面に出す最大の件数。この件数に達したときは、古い販売が出ていないかもしれないと画面に示す。 */
    public static final int 最大件数 = 200;

    public 販売の一覧 {
        行 = List.copyOf(行);
    }

    public boolean 上限に達した() {
        return 行.size() >= 最大件数;
    }

    /** 番号の販売。一覧にないときは空。 */
    public java.util.Optional<販売の概要> 番号の販売(String 番号) {
        return 行.stream().filter(概要 -> 概要.番号().equals(番号)).findFirst();
    }

    public boolean 無い() {
        return 行.isEmpty();
    }

    @Override
    public Iterator<販売の概要> iterator() {
        return 行.iterator();
    }
}
