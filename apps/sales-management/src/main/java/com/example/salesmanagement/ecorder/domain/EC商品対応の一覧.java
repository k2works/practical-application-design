package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.商品コード;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC の商品コードから、本システムの商品コードへの対応（現在有効なもの）。 */
@ValueObject
public record EC商品対応の一覧(Map<EC商品コード, 商品コード> 対応) {

    public EC商品対応の一覧 {
        対応 = Map.copyOf(対応);
    }

    public Optional<商品コード> 商品(EC商品コード EC商品) {
        return Optional.ofNullable(対応.get(EC商品));
    }

    /** 対応の組を、EC 商品コードの順に。 */
    public Stream<Map.Entry<EC商品コード, 商品コード>> 組() {
        return 対応.entrySet().stream().sorted(Map.Entry.comparingByKey(Comparator.comparing(EC商品コード::値)));
    }

    /** 明細の商品が、すべて対応づいているか。 */
    public boolean すべて対応する(EC注文明細の一覧 明細) {
        return 明細.明細().allMatch(行 -> 対応.containsKey(行.商品()));
    }
}
