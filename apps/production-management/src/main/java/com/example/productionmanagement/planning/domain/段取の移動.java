package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** どの作業を、どちらに動かすか。見た並びは、画面を開いたときの並びの目印。 */
@ValueObject
public record 段取の移動(ロット番号 番号, int 工順, 段取の向き 向き, String 見た並び) {
}
