package com.example.salesmanagement.security.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 所属に選べる部門。
 */
@ValueObject
public record 部門一覧(List<部門> 値) implements Iterable<部門> {

    public 部門一覧 {
        値 = List.copyOf(値);
    }

    @Override
    public Iterator<部門> iterator() {
        return 値.iterator();
    }
}
