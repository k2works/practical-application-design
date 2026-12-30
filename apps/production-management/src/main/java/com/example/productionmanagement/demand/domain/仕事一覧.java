package com.example.productionmanagement.demand.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 加工する仕事の並び。 */
@ValueObject
public record 仕事一覧(List<仕事> 値) {

    public 仕事一覧 {
        値 = List.copyOf(値);
    }

    public 仕事一覧 足す(仕事一覧 ほか) {
        return new 仕事一覧(Stream.concat(値.stream(), ほか.値.stream()).toList());
    }
}
