package com.example.salesmanagement.security.domain;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 役割に許す操作の集まり。
 */
@ValueObject
public record 操作の集まり(Set<操作> 値) implements Iterable<操作> {

    public 操作の集まり {
        値 = Set.copyOf(値);
    }

    public static 操作の集まり of(操作... 操作一覧) {
        return new 操作の集まり(Arrays.stream(操作一覧).collect(Collectors.toSet()));
    }

    public boolean 含むか(操作 操作) {
        return 値.contains(操作);
    }

    /** 監査ログに出す、定義の順に並べた名称。 */
    public String 表示() {
        return 値.isEmpty() ? "なし" : 値.stream().sorted().map(Enum::name).collect(Collectors.joining("、"));
    }

    @Override
    public Iterator<操作> iterator() {
        return 値.iterator();
    }
}
