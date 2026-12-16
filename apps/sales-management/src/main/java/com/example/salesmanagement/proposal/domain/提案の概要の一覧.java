package com.example.salesmanagement.proposal.domain;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客の提案履歴。新しい順。 */
@ValueObject
public record 提案の概要の一覧(List<提案の概要> 提案) implements Iterable<提案の概要> {

    public 提案の概要の一覧 {
        提案 = List.copyOf(提案);
    }

    public Stream<提案の概要> stream() {
        return 提案.stream();
    }

    @Override
    public Iterator<提案の概要> iterator() {
        return 提案.iterator();
    }
}
