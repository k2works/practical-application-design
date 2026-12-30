package com.example.productionmanagement.demand.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 販売予測ファイルの 1 行。読み替える前の文字のまま。 */
@ValueObject
public record 予測の行(int 行番号, String コード, String 月, String 数量) {
}
