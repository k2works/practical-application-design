package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品と月の順の需要。 */
@ValueObject
public record 需要一覧(List<需要> 値) {

    public 需要一覧 {
        値 = List.copyOf(値);
    }

    public Optional<需要> 探す(製品コード 製品, LocalDate 月) {
        return 値.stream().filter(一つ -> 一つ.製品().equals(製品) && 一つ.月().equals(月)).findFirst();
    }
}
