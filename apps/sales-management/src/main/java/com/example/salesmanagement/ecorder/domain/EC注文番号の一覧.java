package com.example.salesmanagement.ecorder.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文番号の並び。 */
@ValueObject
public record EC注文番号の一覧(List<EC注文番号> 並び) {

    public EC注文番号の一覧 {
        並び = List.copyOf(並び);
    }
}
