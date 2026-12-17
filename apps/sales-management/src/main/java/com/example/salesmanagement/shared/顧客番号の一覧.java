package com.example.salesmanagement.shared;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客番号の並び。コンテキストの間で、顧客の絞り込みの結果を渡すときに使う。 */
@ValueObject
public record 顧客番号の一覧(List<顧客番号> 番号) implements Iterable<顧客番号> {

    public 顧客番号の一覧 {
        番号 = List.copyOf(番号);
    }

    public static 顧客番号の一覧 空() {
        return new 顧客番号の一覧(List.of());
    }

    public int 件数() {
        return 番号.size();
    }

    @Override
    public Iterator<顧客番号> iterator() {
        return 番号.iterator();
    }
}
