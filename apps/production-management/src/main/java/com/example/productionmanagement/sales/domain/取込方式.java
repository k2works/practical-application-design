package com.example.productionmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** ファイルの行を、すべて取り込んだか、未登録の行だけを取り込んだか。 */
@ValueObject
public enum 取込方式 {
    全件,
    差分のみ
}
