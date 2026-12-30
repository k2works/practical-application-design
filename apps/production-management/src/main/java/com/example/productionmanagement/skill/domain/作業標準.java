package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 技能の手順と判断基準。直すたびに版が増える。 */
@ValueObject
public record 作業標準(技能番号 技能, int 版, String 本文) {

    private static final int 最大の文字数 = 2000;

    public 作業標準 {
        本文 = 本文 == null ? "" : 本文.replace("\r\n", "\n").strip();
        if (本文.isEmpty() || 本文.length() > 最大の文字数) {
            throw new 業務ルール違反("作業標準は、1〜2000 文字で入力してください");
        }
    }
}
