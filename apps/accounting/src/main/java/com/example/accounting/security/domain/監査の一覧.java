package com.example.accounting.security.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 監査ログの記録の並び。 */
@ValueObject
public record 監査の一覧(List<監査の一件> 値) {

    public 監査の一覧 {
        値 = List.copyOf(値);
    }
}
