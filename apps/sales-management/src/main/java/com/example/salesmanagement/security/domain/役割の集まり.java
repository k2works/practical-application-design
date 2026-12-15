package com.example.salesmanagement.security.domain;

import java.util.Iterator;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者が持つ役割の集まり。
 */
@ValueObject
public record 役割の集まり(Set<役割> 役割一覧) implements Iterable<役割> {

    public 役割の集まり {
        役割一覧 = Set.copyOf(役割一覧);
    }

    public static 役割の集まり of(役割... 役割) {
        return new 役割の集まり(Set.of(役割));
    }

    /** 画面と監査ログに出す、定義の順に並べた名称。 */
    public String 表示() {
        return 役割一覧.stream().sorted().map(役割::名称).collect(Collectors.joining("、"));
    }

    @Override
    public Iterator<役割> iterator() {
        return 役割一覧.iterator();
    }
}
