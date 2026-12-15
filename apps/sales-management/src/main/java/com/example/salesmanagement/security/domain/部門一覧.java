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

    public boolean 含むか(String 部門コード) {
        return 値.stream().anyMatch(部門 -> 部門.部門コード().equals(部門コード));
    }

    @Override
    public Iterator<部門> iterator() {
        return 値.iterator();
    }
}
