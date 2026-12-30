package com.example.productionmanagement.diemaking.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 設計変更の発生元と、影響する工程と、追加でかかる日数。 */
@ValueObject
public record 変更の影響(変更の発生元 発生元, 案件の工程 工程, Integer 追加日数) {

    public static final 変更の影響 なし = new 変更の影響(null, null, null);
}
