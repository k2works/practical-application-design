package com.example.salesmanagement.security.domain;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者の管理の画面に並べる利用者。
 */
@ValueObject
public record 利用者の一覧(List<利用者の詳細> 値) implements Iterable<利用者の詳細> {

    public 利用者の一覧 {
        値 = List.copyOf(値);
    }

    @Override
    public Iterator<利用者の詳細> iterator() {
        return 値.iterator();
    }
}
