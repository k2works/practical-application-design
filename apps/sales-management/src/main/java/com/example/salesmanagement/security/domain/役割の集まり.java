package com.example.salesmanagement.security.domain;

import java.util.Iterator;
import java.util.Set;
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

    @Override
    public Iterator<役割> iterator() {
        return 役割一覧.iterator();
    }
}
