package com.example.productionmanagement.diemaking.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 仕様の確定、設計変更、試作確認の記録。発生元、工程、追加日数は、設計変更だけが持つ。 */
@ValueObject
public record 案件の記録(記録の区分 区分, LocalDate 日付, String 内容, 変更の影響 影響) {

    private static final int 最大の文字数 = 500;

    public 案件の記録 {
        内容 = 案件の内容.必須("内容", 内容, 最大の文字数);
    }
}
