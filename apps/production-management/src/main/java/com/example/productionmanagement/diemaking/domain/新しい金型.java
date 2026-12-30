package com.example.productionmanagement.diemaking.domain;

import com.example.productionmanagement.master.domain.金型コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 台帳に登録する金型。 */
@ValueObject
public record 新しい金型(金型コード コード, String 名称, LocalDate 製作日, String 保管場所) {

    private static final int 最大の文字数 = 100;

    public 新しい金型 {
        名称 = 案件の内容.必須("金型名", 名称, 最大の文字数);
        保管場所 = 案件の内容.必須("保管場所", 保管場所, 最大の文字数);
    }
}
