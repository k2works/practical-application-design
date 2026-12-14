package com.example.salesmanagement.retail.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売を確定できない理由の集まり。業務の言葉で持つ。
 */
@ValueObject
public record 確定できない理由(List<String> 理由) {

    public 確定できない理由 {
        理由 = List.copyOf(理由);
    }

    public boolean 無い() {
        return 理由.isEmpty();
    }

    public String 最初の理由() {
        return 理由.getFirst();
    }
}
