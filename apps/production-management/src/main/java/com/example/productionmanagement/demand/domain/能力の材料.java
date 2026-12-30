package com.example.productionmanagement.demand.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 能力計画を組み立てる材料。 */
@ValueObject
public record 能力の材料(工程の標準一覧 標準, 仕事一覧 ロットの残り, ロット済一覧 ロット済) {
}
