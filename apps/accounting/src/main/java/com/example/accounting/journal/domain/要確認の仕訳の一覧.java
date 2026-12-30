package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** その月に記帳した訂正と決算整理の一覧。 */
@ValueObject
public record 要確認の仕訳の一覧(List<要確認の仕訳> 値) {

    public 要確認の仕訳の一覧 {
        値 = List.copyOf(値);
    }
}
