package com.example.accounting.ledger.domain;

import com.example.accounting.shared.勘定科目コード;
import java.util.List;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 科目の増減の一覧。
 * 1 つの科目は 1 回だけ現れ、コードの順に並ぶ。
 */
@ValueObject
public record 科目の増減の一覧(List<科目の増減> 値) {

    public 科目の増減の一覧 {
        値 = List.copyOf(値);
    }

    /** 同じ科目の増減は、足して 1 つにする。 */
    public 科目の増減の一覧 合わせる(科目の増減の一覧 後) {
        return new 科目の増減の一覧(Stream.concat(値.stream(), 後.値.stream())
                .collect(Collectors.toMap(一つ -> 一つ.科目().値(), Function.identity(), 科目の増減::足す, TreeMap::new))
                .values().stream().toList());
    }

    /** 記録がない科目は、動きがないものとして答える。 */
    public 科目の増減 科目で探す(勘定科目コード 科目) {
        return 値.stream().filter(一つ -> 一つ.科目().equals(科目)).findFirst().orElseGet(() -> 科目の増減.なし(科目));
    }
}
