package com.example.salesmanagement.shared;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 購買の実績の並び。購買の条件に合う顧客の照会が返す。顧客番号の順。 */
@ValueObject
public record 購買の実績の集まり(List<購買の実績> 実績) implements Iterable<購買の実績> {

    public 購買の実績の集まり {
        実績 = List.copyOf(実績);
    }

    public static 購買の実績の集まり 空() {
        return new 購買の実績の集まり(List.of());
    }

    public 顧客番号の一覧 番号() {
        return new 顧客番号の一覧(実績.stream().map(購買の実績::顧客番号).toList());
    }

    public int 件数() {
        return 実績.size();
    }

    @Override
    public Iterator<購買の実績> iterator() {
        return 実績.iterator();
    }
}
