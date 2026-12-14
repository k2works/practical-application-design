package com.example.salesmanagement.security.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ログインIDの一覧。
 */
@ValueObject
public record ログインIDの一覧(List<ログインID> 値) implements Iterable<ログインID> {

    public ログインIDの一覧 {
        値 = List.copyOf(値);
    }

    public boolean 無い() {
        return 値.isEmpty();
    }

    @Override
    public Iterator<ログインID> iterator() {
        return 値.iterator();
    }
}
