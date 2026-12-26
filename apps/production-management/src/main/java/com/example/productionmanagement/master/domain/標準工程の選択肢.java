package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 標準工程の設定で選べる工程、設備、金型。 */
@ValueObject
public record 標準工程の選択肢(工程一覧 工程, 設備一覧 設備, 金型一覧 金型) {
}
