package com.example.salesmanagement.security.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 期間にある記録の、対象の表の名前（重複なし）。画面で、対象の表を選ぶ候補になる。 */
@ValueObject
public record 対象の表の一覧(List<String> 名前) {

    public 対象の表の一覧 {
        名前 = List.copyOf(名前);
    }
}
