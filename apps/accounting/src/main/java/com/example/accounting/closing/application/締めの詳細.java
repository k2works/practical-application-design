package com.example.accounting.closing.application;

import com.example.accounting.journal.domain.要確認の仕訳;
import com.example.accounting.period.domain.締めの操作;
import com.example.accounting.period.domain.締めの条件;
import java.util.List;
import java.util.Optional;

/** 1 つの期間の、締めの条件、最後の操作と履歴、その月の訂正と決算整理。 */
public record 締めの詳細(締めの対象 対象, 締めの条件 条件, Optional<締めの操作> 最後の操作,
        int 最後の操作の番号, List<要確認の仕訳> 要確認,
        List<締めの操作> 履歴) {

    public 締めの詳細 {
        要確認 = List.copyOf(要確認);
        履歴 = List.copyOf(履歴);
    }
}
