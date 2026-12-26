package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.入力の文字列;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客が付けている製品コード。発注ファイルの製品を、自社の製品に読み替えるのに使う。 */
@ValueObject
public record 顧客側製品コード(String 値) {

    private static final int 最大の文字数 = 50;

    public static 顧客側製品コード 新しく付ける(String 入力) {
        return new 顧客側製品コード(new 入力の文字列("顧客側製品コード", 入力).必須().以内(最大の文字数).値());
    }
}
