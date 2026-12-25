package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 販売反応を見たあとの判断。区分と、理由（必須、200 文字まで）。追記だけで、あとから変えない。 */
@ValueObject
public record 企画の判断(判断の区分 区分, String 理由, LocalDateTime 日時) {

    /** 理由の文字数の上限。 */
    public static final int 理由の上限 = 200;

    public 企画の判断 {
        if (区分 == null) {
            throw new 業務ルール違反("判断は、継続・改良・終了から選んでください");
        }
        if (理由 == null || 理由.isBlank()) {
            throw new 業務ルール違反("理由を入力してください");
        }
        理由 = 理由.strip();
        if (理由.length() > 理由の上限) {
            throw new 業務ルール違反("理由は " + 理由の上限 + " 文字以内で入力してください");
        }
    }
}
