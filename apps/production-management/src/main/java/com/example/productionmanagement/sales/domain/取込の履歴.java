package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 画面に出す、取込 1 件。 */
@ValueObject
public record 取込の履歴(String 取込番号, String 取込日時, String ファイル名, int 取込行数, String 受注番号, String 実行者) {
}
