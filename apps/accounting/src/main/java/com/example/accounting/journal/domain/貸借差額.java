package com.example.accounting.journal.domain;

import com.example.accounting.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 貸借差額。
 * 借方の合計から貸方の合計を引いた額。正なら借方が多い。
 */
@ValueObject
public record 貸借差額(金額 値) {

    public boolean 一致している() {
        return 値.ゼロである();
    }

    /** 多いほうの側と、その額を業務の言葉で表す。 */
    String 説明() {
        return 値.負である()
                ? "貸方が " + 値.符号を反転する().表示() + "多くなっています。"
                : "借方が " + 値.表示() + "多くなっています。";
    }
}
