package com.example.productionmanagement.diemaking.domain;

import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受付のときに営業が入力する内容。デザイン図は、図面の番号やファイル名を控える。 */
@ValueObject
public record 案件の内容(顧客コード 発注元, String 製品名, String デザイン図, 案件の納期 納期) {

    private static final int 最大の文字数 = 100;

    public 案件の内容 {
        製品名 = 必須("対象の製品", 製品名, 最大の文字数);
        デザイン図 = 必須("デザイン図", デザイン図, 最大の文字数);
    }

    static String 必須(String 項目, String 値, int 上限) {
        String 文 = 値 == null ? "" : 値.strip();
        if (文.isEmpty() || 文.length() > 上限) {
            throw new 業務ルール違反(項目 + "は、1〜" + 上限 + " 文字で入力してください");
        }
        return 文;
    }
}
