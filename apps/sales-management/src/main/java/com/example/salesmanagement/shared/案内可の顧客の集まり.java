package com.example.salesmanagement.shared;

import java.util.Iterator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 案内可の顧客の並び。 */
@ValueObject
public record 案内可の顧客の集まり(List<案内可の顧客> 顧客) implements Iterable<案内可の顧客> {

    public 案内可の顧客の集まり {
        顧客 = List.copyOf(顧客);
    }

    public int 件数() {
        return 顧客.size();
    }

    @Override
    public Iterator<案内可の顧客> iterator() {
        return 顧客.iterator();
    }
}
