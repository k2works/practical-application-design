package com.example.salesmanagement.shared;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 仕入先の並び。画面で選ばせるときに使う。 */
@ValueObject
public record 仕入先の一覧(List<仕入先> 仕入先) {

    public 仕入先の一覧 {
        仕入先 = List.copyOf(仕入先);
    }
}
