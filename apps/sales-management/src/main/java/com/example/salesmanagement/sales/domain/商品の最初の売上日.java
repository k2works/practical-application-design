package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 商品ごとの、最初の売上日。売れたことがない商品は含まない。 */
@ValueObject
public record 商品の最初の売上日(Map<商品コード, LocalDate> 日) {

    public 商品の最初の売上日 {
        日 = Map.copyOf(日);
    }

    public Optional<LocalDate> 商品(商品コード 商品) {
        return Optional.ofNullable(日.get(商品));
    }
}
