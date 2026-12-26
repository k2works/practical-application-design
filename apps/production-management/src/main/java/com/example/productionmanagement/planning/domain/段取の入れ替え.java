package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 段取順を入れ替えた後の、2 つの作業。 */
@ValueObject
public record 段取の入れ替え(段取の行 先, 段取の行 後) {
}
