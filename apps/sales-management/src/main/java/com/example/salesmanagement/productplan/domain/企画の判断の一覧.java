package com.example.salesmanagement.productplan.domain;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 企画の判断の履歴。新しい順。 */
@ValueObject
public record 企画の判断の一覧(List<企画の判断> 判断) implements Iterable<企画の判断> {

    public 企画の判断の一覧 {
        判断 = List.copyOf(判断);
    }

    public int 件数() {
        return 判断.size();
    }

    public Stream<企画の判断> stream() {
        return 判断.stream();
    }

    /** いちばん新しい判断。まだ判断がなければ空。 */
    public Optional<企画の判断> 最新() {
        return 判断.stream().findFirst();
    }

    @Override
    public Iterator<企画の判断> iterator() {
        return 判断.iterator();
    }
}
