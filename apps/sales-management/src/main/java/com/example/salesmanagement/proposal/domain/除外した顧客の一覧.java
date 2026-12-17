package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 案内の対象から外した顧客の番号。氏名は持たない（IT7 Q11）。同じ顧客は重ねない。 */
@ValueObject
public final class 除外した顧客の一覧 implements Iterable<顧客番号> {

    private final List<顧客番号> 顧客;

    public 除外した顧客の一覧(List<顧客番号> 番号) {
        this.顧客 = 番号.stream().distinct().toList();
    }

    public static 除外した顧客の一覧 なし() {
        return new 除外した顧客の一覧(List.of());
    }

    public int 件数() {
        return 顧客.size();
    }

    public boolean 含む(顧客番号 番号) {
        return 顧客.contains(番号);
    }

    public Stream<顧客番号> 番号() {
        return 顧客.stream();
    }

    @Override
    public Iterator<顧客番号> iterator() {
        return 顧客.iterator();
    }

    @Override
    public boolean equals(Object 相手) {
        return 相手 instanceof 除外した顧客の一覧 他 && 顧客.equals(他.顧客);
    }

    @Override
    public int hashCode() {
        return Objects.hash(顧客);
    }
}
